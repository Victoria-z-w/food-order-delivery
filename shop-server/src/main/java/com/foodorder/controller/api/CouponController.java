package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.entity.Coupon;
import com.foodorder.service.CouponService;
import com.foodorder.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序优惠券接口
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    /**
     * 获取可领取的优惠券列表
     *
     * @return 有效优惠券列表
     */
    @GetMapping("/coupons")
    public Result<List<Coupon>> listCoupons() {
        return Result.success(couponService.listAvailableCoupons());
    }

    /**
     * 获取当前用户已领取的优惠券
     *
     * @param status 状态筛选 UNUSED/USED/EXPIRED，可选
     * @return 用户优惠券列表
     */
    @GetMapping("/user/coupons")
    public Result<List<Map<String, Object>>> listUserCoupons(
            @RequestParam(required = false) String status) {
        return Result.success(couponService.listUserCoupons(SecurityUtils.getCurrentUserId(), status));
    }

    /**
     * 领取优惠券
     *
     * @param couponId 优惠券ID
     */
    @PostMapping("/coupons/{couponId}/receive")
    public Result<?> receive(@PathVariable Long couponId) {
        return Result.success(couponService.receiveCoupon(SecurityUtils.getCurrentUserId(), couponId));
    }
}
