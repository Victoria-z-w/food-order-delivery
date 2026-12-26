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
    private final AddressMapper addressMapper;
    private final AdminUserMapper adminUserMapper;
    private final RefundRequestMapper refundRequestMapper;
    private final OrderReviewMapper orderReviewMapper;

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

        Store store = storeMapper.selectById(request.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("商家未营业，不能提交新订单");
        }
        if ("DELIVERY".equals(request.getDeliveryType()) && request.getAddressId() == null) {
            throw new BusinessException("请填写配送地址和联系电话");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CreateOrderRequest.OrderItemRequest itemReq : items) {
            Product product = productMapper.selectById(itemReq.getProductId());
            if (product == null || product.getStatus() != 1) {
                throw new BusinessException("商品已停售，不能下单");
            }
            if (!request.getStoreId().equals(product.getStoreId())) {
                throw new BusinessException("一张订单只允许包含同一家商家的商品");
            }
            BigDecimal price = product.getPrice();
            String skuName = null;
            Long skuId = itemReq.getSkuId();
            if (skuId == null) {
                ProductSku defaultSku = productSkuMapper.selectOne(new LambdaQueryWrapper<ProductSku>()
                        .eq(ProductSku::getProductId, product.getId())
                        .eq(ProductSku::getIsDefault, 1)
                        .last("limit 1"));
                if (defaultSku != null) {
                    skuId = defaultSku.getId();
                }
            }
            if (skuId != null) {
                ProductSku sku = productSkuMapper.selectById(skuId);
                if (sku == null || !product.getId().equals(sku.getProductId())) {
                    throw new BusinessException("规格不存在");
                }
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
        order.setPayStatus("UNPAID");
        order.setDeliveryType(request.getDeliveryType());
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setDeliveryFee(deliveryFee);
        order.setPackingFee(packingFee);
        order.setPayAmount(payAmount);
        order.setAddressId(request.getAddressId());
        order.setUserCouponId(request.getUserCouponId());
        order.setRemark(request.getRemark());
        if (request.getAddressId() != null) {
            Address address = addressMapper.selectById(request.getAddressId());
            if (address == null || !address.getUserId().equals(userId)) {
                throw new BusinessException("配送地址不存在");
            }
            order.setContactName(address.getName());
            order.setContactPhone(address.getPhone());
            String region = String.join("",
                    address.getProvince() == null ? "" : address.getProvince(),
                    address.getCity() == null ? "" : address.getCity(),
                    address.getDistrict() == null ? "" : address.getDistrict());
            order.setDeliveryAddress(region + address.getAddress());
        }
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
    public OrderDetailVO payOrder(Long userId, Long orderId, boolean useCoupon) {
        Order order = getUserOrder(userId, orderId);
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new BusinessException("订单状态不正确");
        }
        boolean redeem = useCoupon
                && order.getUserCouponId() != null
                && order.getDiscountAmount() != null
                && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0;
        if (!redeem && order.getDiscountAmount() != null && order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal payAmount = order.getPayAmount() == null ? BigDecimal.ZERO : order.getPayAmount();
            order.setPayAmount(payAmount.add(order.getDiscountAmount()));
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setUserCouponId(null);
        }
        order.setStatus(OrderStatus.PAID.name());
        order.setPayStatus("PAID");
        order.setPaidAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        if (redeem) {
            UserCoupon uc = userCouponMapper.selectById(order.getUserCouponId());
            if (uc != null && "UNUSED".equals(uc.getStatus())) {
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
        boolean pickup = "PICKUP".equals(order.getDeliveryType());
        if (pickup) {
            if (!List.of(OrderStatus.READY.name(), OrderStatus.DELIVERED.name()).contains(order.getStatus())) {
                throw new BusinessException("到店自取需等出餐完成后才能确认");
            }
        } else if (!OrderStatus.DELIVERED.name().equals(order.getStatus())) {
            throw new BusinessException("骑手送达后才能确认收餐");
        }
        order.setStatus(OrderStatus.COMPLETED.name());
        order.setCompleteTime(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);
        return toDetailVO(order);
    }

    public PageResult<OrderDetailVO> pageOrders(int page, int size, String status, Long storeId, Long riderId) {
        Page<Order> p = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreatedAt);
        if (status != null && !status.isBlank()) {
            if (status.contains(",")) {
                wrapper.in(Order::getStatus, List.of(status.split(",")));
            } else {
                wrapper.eq(Order::getStatus, status);
            }
        }
        if (storeId != null) wrapper.eq(Order::getStoreId, storeId);
        if (riderId != null) wrapper.eq(Order::getRiderId, riderId);
        Page<Order> result = orderMapper.selectPage(p, wrapper);
        List<OrderDetailVO> records = result.getRecords().stream().map(this::toDetailVO).toList();
        return new PageResult<>(records, result.getTotal(), page, size);
    }

    public List<OrderDetailVO> listByStatuses(Long storeId, Long riderId, List<String> statuses) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<Order>().orderByAsc(Order::getCreatedAt);
        if (storeId != null) wrapper.eq(Order::getStoreId, storeId);
        if (riderId != null) wrapper.eq(Order::getRiderId, riderId);
        if (statuses != null && !statuses.isEmpty()) wrapper.in(Order::getStatus, statuses);
        return orderMapper.selectList(wrapper).stream().map(this::toDetailVO).toList();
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
        if (order.getRiderId() != null) {
            AdminUser rider = adminUserMapper.selectById(order.getRiderId());
            if (rider != null) vo.setRiderName(rider.getNickname());
        }
        vo.setItems(orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())));
        vo.setRefund(refundRequestMapper.selectOne(new LambdaQueryWrapper<RefundRequest>()
                .eq(RefundRequest::getOrderId, order.getId())
                .orderByDesc(RefundRequest::getId)
                .last("limit 1")));
        vo.setReview(orderReviewMapper.selectOne(new LambdaQueryWrapper<OrderReview>()
                .eq(OrderReview::getOrderId, order.getId())
                .last("limit 1")));
        return vo;
    }

    private String generateOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(1000, 9999);
        return "FO" + time + random;
    }
}
