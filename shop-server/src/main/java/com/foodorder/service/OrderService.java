package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.common.PageResult;
import com.foodorder.dto.request.CreateOrderRequest;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.entity.*;
import com.foodorder.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单服务
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CartMapper cartMapper;
    private final UserCouponMapper userCouponMapper;
    private final CouponMapper couponMapper;
    private final StoreMapper storeMapper;
    private final UserMapper userMapper;

    @Value("${food-order.delivery-fee:5.00}")
    private BigDecimal defaultDeliveryFee;
    @Value("${food-order.packing-fee:2.00}")
    private BigDecimal defaultPackingFee;

    @Transactional
    public OrderDetailVO createOrder(Long userId, CreateOrderRequest request) {
        List<CreateOrderRequest.OrderItemRequest> items = request.getItems();
        if (items == null || items.isEmpty()) {
            List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
            if (carts.isEmpty()) {
                throw new BusinessException("购物车为空");
            }
            items = carts.stream().map(c -> {
                CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
                item.setProductId(c.getProductId());
                item.setSkuId(c.getSkuId());
                item.setQuantity(c.getQuantity());
                return item;
            }).toList();
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderRequest.OrderItemRequest itemReq : items) {
            Product product = productMapper.selectById(itemReq.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品 " + itemReq.getProductId() + " 不可用");
            }
            BigDecimal price = product.getPrice();
            String skuName = null;
            if (itemReq.getSkuId() != null) {
                ProductSku sku = productSkuMapper.selectById(itemReq.getSkuId());
                if (sku == null) throw new BusinessException("规格不存在");
                price = sku.getPrice();
                skuName = sku.getSkuName() + ":" + sku.getSkuValues();
            }
            OrderItem oi = new OrderItem();
            oi.setProductId(product.getId());
            oi.setProductName(product.getName());
            oi.setProductImage(product.getImage());
            oi.setSkuName(skuName);
            oi.setPrice(price);
            oi.setQuantity(itemReq.getQuantity());
            orderItems.add(oi);
            totalAmount = totalAmount.add(price.multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (request.getUserCouponId() != null) {
            UserCoupon uc = userCouponMapper.selectById(request.getUserCouponId());
            if (uc != null && uc.getUserId().equals(userId) && "UNUSED".equals(uc.getStatus())) {
                Coupon coupon = couponMapper.selectById(uc.getCouponId());
                if (coupon != null && totalAmount.compareTo(coupon.getMinimumAmount()) >= 0) {
                    discountAmount = coupon.getDiscountAmount();
                }
            }
        }

        BigDecimal deliveryFee = "DELIVERY".equals(request.getDeliveryType()) ? defaultDeliveryFee : BigDecimal.ZERO;
        BigDecimal packingFee = defaultPackingFee;
        BigDecimal payAmount = totalAmount.add(deliveryFee).add(packingFee).subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) payAmount = BigDecimal.ZERO;

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setStoreId(request.getStoreId());
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        order.setDeliveryType(request.getDeliveryType());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setDeliveryFee(deliveryFee);
        order.setPackingFee(packingFee);
        order.setPayAmount(payAmount);
        order.setAddressId(request.getAddressId());
        order.setUserCouponId(request.getUserCouponId());
        order.setRemark(request.getRemark());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        for (OrderItem oi : orderItems) {
            oi.setOrderId(order.getId());
            orderItemMapper.insert(oi);
        }
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        return getDetail(userId, order.getId());
    }

    public List<OrderDetailVO> listOrders(Long userId, String status) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId).orderByDesc(Order::getCreatedAt);
        if (status != null && !status.isBlank()) {
            wrapper.eq(Order::getStatus, status);
        }
        return orderMapper.selectList(wrapper).stream().map(this::toDetailVO).toList();
    }

    public OrderDetailVO getDetail(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || (userId != null && !order.getUserId().equals(userId))) {
            throw new BusinessException("订单不存在");
        }
        return toDetailVO(order);
    }

    @Transactional
    public OrderDetailVO cancelOrder(Long userId, Long orderId) {
        Order order = getUserOrder(userId, orderId);
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new BusinessException("当前状态不可取消");
        }
        order.setStatus(OrderStatus.CANCELLED.name());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return toDetailVO(order);
    }

    @Transactional
    public OrderDetailVO payOrder(Long userId, Long orderId) {
        Order order = getUserOrder(userId, orderId);
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        order.setStatus(OrderStatus.PAID.name());
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        if (order.getUserCouponId() != null) {
            UserCoupon uc = userCouponMapper.selectById(order.getUserCouponId());
            if (uc != null) {
                uc.setStatus("USED");
                uc.setUsedAt(LocalDateTime.now());
                userCouponMapper.updateById(uc);
            }
        }

        return toDetailVO(order);
    }

    @Transactional
    public OrderDetailVO confirmOrder(Long userId, Long orderId) {
        Order order = getUserOrder(userId, orderId);
        if (!List.of(OrderStatus.DELIVERING.name(), OrderStatus.PAID.name(), OrderStatus.PREPARING.name())
                .contains(order.getStatus())) {
            throw new BusinessException("当前状态不可确认收货");
        }
        order.setStatus(OrderStatus.COMPLETED.name());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return toDetailVO(order);
    }

    public PageResult<OrderDetailVO> pageOrders(int page, int size, String status, Long storeId) {
        Page<Order> p = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreatedAt);
        if (status != null && !status.isBlank()) wrapper.eq(Order::getStatus, status);
        if (storeId != null) wrapper.eq(Order::getStoreId, storeId);
        Page<Order> result = orderMapper.selectPage(p, wrapper);
        List<OrderDetailVO> records = result.getRecords().stream().map(this::toDetailVO).toList();
        return new PageResult<>(records, result.getTotal(), page, size);
    }

    @Transactional
    public void updateStatus(Long orderId, String status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new BusinessException("订单不存在");
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    private Order getUserOrder(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    private OrderDetailVO toDetailVO(Order order) {
        OrderDetailVO vo = new OrderDetailVO();
        BeanUtils.copyProperties(order, vo);
        Store store = storeMapper.selectById(order.getStoreId());
        if (store != null) vo.setStoreName(store.getName());
        vo.setItems(orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
        return vo;
    }

    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "FO" + time + random;
    }
}
