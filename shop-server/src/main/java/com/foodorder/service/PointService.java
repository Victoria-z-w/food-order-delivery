package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.common.PageResult;
import com.foodorder.entity.Order;
import com.foodorder.dto.request.PointAdjustRequest;
import com.foodorder.dto.response.PointRecordAdminVO;
import com.foodorder.dto.response.PointsSummaryVO;
import com.foodorder.entity.*;
import com.foodorder.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class PointService {

    public static final String TYPE_EARN_ORDER = "EARN_ORDER";
    public static final String TYPE_EXCHANGE = "EXCHANGE";
    public static final String TYPE_ADMIN_ADD = "ADMIN_ADD";
    public static final String TYPE_ADMIN_DEDUCT = "ADMIN_DEDUCT";
    public static final String RULE_ORDER_CONSUME = "ORDER_CONSUME";

    private final UserPointsMapper userPointsMapper;
    private final PointRecordMapper pointRecordMapper;
    private final PointRuleMapper pointRuleMapper;
    private final PointProductMapper pointProductMapper;
    private final PointExchangeRecordMapper pointExchangeRecordMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final CouponService couponService;
    private final CouponMapper couponMapper;

    public UserPoints getOrCreateAccount(Long userId) {
        UserPoints account = userPointsMapper.selectOne(
                new LambdaQueryWrapper<UserPoints>().eq(UserPoints::getUserId, userId));
        if (account != null) {
            return account;
        }
        account = new UserPoints();
        account.setUserId(userId);
        account.setCurrentPoints(0);
        account.setTotalPoints(0);
        account.setUsedPoints(0);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());
        userPointsMapper.insert(account);
        return account;
    }

    public PointsSummaryVO getSummary(Long userId) {
        UserPoints account = getOrCreateAccount(userId);
        PointsSummaryVO vo = new PointsSummaryVO();
        vo.setCurrentPoints(account.getCurrentPoints());
        vo.setTotalPoints(account.getTotalPoints());
        vo.setUsedPoints(account.getUsedPoints());
        vo.setTodayEarned(sumTodayEarned(userId));
        long exchangeCount = pointExchangeRecordMapper.selectCount(
                new LambdaQueryWrapper<PointExchangeRecord>().eq(PointExchangeRecord::getUserId, userId));
        vo.setExchangeCount((int) exchangeCount);
        return vo;
    }

    public List<PointRecord> listUserRecords(Long userId, int page, int size) {
        Page<PointRecord> p = new Page<>(page, size);
        Page<PointRecord> result = pointRecordMapper.selectPage(p,
                new LambdaQueryWrapper<PointRecord>()
                        .eq(PointRecord::getUserId, userId)
                        .orderByDesc(PointRecord::getCreatedAt));
        return result.getRecords();
    }

    @Transactional
    public List<PointProduct> listMallProducts() {
        List<Coupon> coupons = couponService.listAll();
        LocalDateTime now = LocalDateTime.now();
        ensureCouponProducts(coupons, now);
        Map<Long, Coupon> couponMap = coupons.stream()
                .collect(Collectors.toMap(Coupon::getId, coupon -> coupon, (a, b) -> a));
        return pointProductMapper.selectList(new LambdaQueryWrapper<PointProduct>()
                        .eq(PointProduct::getStatus, 1)
                        .gt(PointProduct::getStock, 0)
                        .orderByAsc(PointProduct::getNeedPoints))
                .stream()
                .filter(product -> product.getCouponId() == null || couponOnShelf(couponMap.get(product.getCouponId()), now))
                .toList();
    }

    /** 管理端启用且未过期的优惠券，自动补成积分商城商品。已有兑换项保持原积分和名称。 */
    private void ensureCouponProducts(List<Coupon> coupons, LocalDateTime now) {
        Set<Long> linked = pointProductMapper.selectList(new LambdaQueryWrapper<PointProduct>()
                        .eq(PointProduct::getType, "COUPON")
                        .isNotNull(PointProduct::getCouponId))
                .stream()
                .map(PointProduct::getCouponId)
                .collect(Collectors.toSet());
        for (Coupon coupon : coupons) {
            if (!couponOnShelf(coupon, now) || linked.contains(coupon.getId())) {
                continue;
            }
            int total = coupon.getTotalCount() == null ? 999 : coupon.getTotalCount();
            int received = coupon.getReceivedCount() == null ? 0 : coupon.getReceivedCount();
            int stock = Math.max(total - received, 0);
            if (stock <= 0) {
                continue;
            }
            int points = coupon.getDiscountAmount() == null
                    ? 100
                    : Math.max(50, coupon.getDiscountAmount().multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.DOWN).intValue());
            PointProduct product = new PointProduct();
            product.setName(coupon.getName());
            product.setImage("/static/products/cola.jpg");
            product.setType("COUPON");
            product.setNeedPoints(points);
            product.setCouponId(coupon.getId());
            product.setStock(stock);
            product.setStatus(1);
            product.setCreatedAt(now);
            product.setUpdatedAt(now);
            pointProductMapper.insert(product);
        }
    }

    private boolean couponOnShelf(Coupon coupon, LocalDateTime now) {
        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
            return false;
        }
        return coupon.getEndTime() == null || !now.isAfter(coupon.getEndTime());
    }

    /**
     * 订单支付成功后发放积分（幂等）
     */
    @Transactional
    public void addOrderPoints(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return;
        }
        if (!OrderStatus.PAID.name().equals(order.getStatus())
                && !OrderStatus.ACCEPTED.name().equals(order.getStatus())
                && !OrderStatus.PREPARING.name().equals(order.getStatus())
                && !OrderStatus.DELIVERING.name().equals(order.getStatus())
                && !OrderStatus.COMPLETED.name().equals(order.getStatus())) {
            return;
        }
        long exists = pointRecordMapper.selectCount(new LambdaQueryWrapper<PointRecord>()
                .eq(PointRecord::getType, TYPE_EARN_ORDER)
                .eq(PointRecord::getBusinessId, orderId));
        if (exists > 0) {
            return;
        }
        PointRule rule = pointRuleMapper.selectOne(new LambdaQueryWrapper<PointRule>()
                .eq(PointRule::getRuleType, RULE_ORDER_CONSUME));
        if (rule == null || rule.getStatus() == null || rule.getStatus() != 1) {
            return;
        }
        BigDecimal payAmount = order.getPayAmount();
        if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        int points = payAmount.multiply(rule.getRuleValue()).setScale(0, RoundingMode.DOWN).intValue();
        if (points <= 0) {
            return;
        }
        applyChange(order.getUserId(), TYPE_EARN_ORDER, points, orderId,
                "订单消费获得积分");
    }

    @Transactional
    public PointExchangeRecord exchange(Long userId, Long productId) {
        PointProduct product = pointProductMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("兑换商品不存在或已下架");
        }
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new BusinessException("库存不足");
        }
        UserPoints account = getOrCreateAccount(userId);
        if (account.getCurrentPoints() < product.getNeedPoints()) {
            throw new BusinessException("积分不足");
        }
        applyChange(userId, TYPE_EXCHANGE, -product.getNeedPoints(), null,
                "兑换" + product.getName());

        product.setStock(product.getStock() - 1);
        product.setUpdatedAt(LocalDateTime.now());
        pointProductMapper.updateById(product);

        PointExchangeRecord exchange = new PointExchangeRecord();
        exchange.setUserId(userId);
        exchange.setPointProductId(productId);
        exchange.setConsumePoints(product.getNeedPoints());
        exchange.setStatus("SUCCESS");
        exchange.setCreatedAt(LocalDateTime.now());
        pointExchangeRecordMapper.insert(exchange);

        if ("COUPON".equalsIgnoreCase(product.getType()) && product.getCouponId() != null) {
            couponService.receiveCoupon(userId, product.getCouponId());
        }
        PointRecord last = pointRecordMapper.selectOne(new LambdaQueryWrapper<PointRecord>()
                .eq(PointRecord::getUserId, userId)
                .eq(PointRecord::getType, TYPE_EXCHANGE)
                .orderByDesc(PointRecord::getId)
                .last("LIMIT 1"));
        if (last != null) {
            last.setBusinessId(exchange.getId());
            pointRecordMapper.updateById(last);
        }
        return exchange;
    }

    @Transactional
    public void adminAddPoints(Long userId, PointAdjustRequest request) {
        String remark = StringUtils.hasText(request.getRemark()) ? request.getRemark() : "管理员增加积分";
        applyChange(userId, TYPE_ADMIN_ADD, request.getPoints(), null, remark);
    }

    @Transactional
    public void adminDeductPoints(Long userId, PointAdjustRequest request) {
        UserPoints account = getOrCreateAccount(userId);
        if (account.getCurrentPoints() < request.getPoints()) {
            throw new BusinessException("用户积分不足，无法扣除");
        }
        String remark = StringUtils.hasText(request.getRemark()) ? request.getRemark() : "管理员扣除积分";
        applyChange(userId, TYPE_ADMIN_DEDUCT, -request.getPoints(), null, remark);
    }

    private void applyChange(Long userId, String type, int delta, Long businessId, String remark) {
        UserPoints account = getOrCreateAccount(userId);
        int before = account.getCurrentPoints();
        int after = before + delta;
        if (after < 0) {
            throw new BusinessException("积分不足");
        }
        account.setCurrentPoints(after);
        if (delta > 0) {
            account.setTotalPoints(account.getTotalPoints() + delta);
        } else {
            account.setUsedPoints(account.getUsedPoints() + Math.abs(delta));
        }
        account.setUpdatedAt(LocalDateTime.now());
        userPointsMapper.updateById(account);

        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setPoints(after);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
        }

        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setPoints(delta);
        record.setBeforePoints(before);
        record.setAfterPoints(after);
        record.setBusinessId(businessId);
        record.setRemark(remark);
        record.setCreatedAt(LocalDateTime.now());
        pointRecordMapper.insert(record);
    }

    private int sumTodayEarned(Long userId) {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);
        List<PointRecord> list = pointRecordMapper.selectList(new LambdaQueryWrapper<PointRecord>()
                .eq(PointRecord::getUserId, userId)
                .gt(PointRecord::getPoints, 0)
                .between(PointRecord::getCreatedAt, start, end));
        return list.stream().mapToInt(PointRecord::getPoints).sum();
    }

    public PageResult<PointRecordAdminVO> pageAdminRecords(int page, int size, String keyword, String type) {
        Page<PointRecord> p = new Page<>(page, size);
        LambdaQueryWrapper<PointRecord> wrapper = new LambdaQueryWrapper<PointRecord>()
                .orderByDesc(PointRecord::getCreatedAt);
        if (StringUtils.hasText(type)) {
            wrapper.eq(PointRecord::getType, type);
        }
        if (StringUtils.hasText(keyword)) {
            List<User> users = userMapper.selectList(new LambdaQueryWrapper<User>()
                    .like(User::getNickname, keyword).or().like(User::getPhone, keyword));
            if (users.isEmpty()) {
                wrapper.like(PointRecord::getRemark, keyword);
            } else {
                wrapper.and(w -> {
                    w.like(PointRecord::getRemark, keyword);
                    for (User u : users) {
                        w.or().eq(PointRecord::getUserId, u.getId());
                    }
                });
            }
        }
        Page<PointRecord> result = pointRecordMapper.selectPage(p, wrapper);
        List<PointRecordAdminVO> vos = new java.util.ArrayList<>();
        for (PointRecord r : result.getRecords()) {
            PointRecordAdminVO vo = new PointRecordAdminVO();
            vo.setId(r.getId());
            vo.setUserId(r.getUserId());
            vo.setType(r.getType());
            vo.setPoints(r.getPoints());
            vo.setBeforePoints(r.getBeforePoints());
            vo.setAfterPoints(r.getAfterPoints());
            vo.setBusinessId(r.getBusinessId());
            vo.setRemark(r.getRemark());
            vo.setCreatedAt(r.getCreatedAt());
            User u = userMapper.selectById(r.getUserId());
            if (u != null) {
                vo.setUserNickname(u.getNickname());
                vo.setUserPhone(u.getPhone());
            }
            vos.add(vo);
        }
        return new PageResult<>(vos, result.getTotal(), result.getCurrent(), result.getSize());
    }
}
