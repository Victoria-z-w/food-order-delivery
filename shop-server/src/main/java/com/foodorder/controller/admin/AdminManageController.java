package com.foodorder.controller.admin;

import com.foodorder.common.Result;
import com.foodorder.entity.Banner;
import com.foodorder.entity.Coupon;
import com.foodorder.entity.Store;
import com.foodorder.service.CouponService;
import com.foodorder.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台优惠券、Banner、门店接口
 */
@RestController
@RequiredArgsConstructor
public class AdminManageController {

    private final CouponService couponService;
    private final StoreService storeService;

    /**
     * 获取优惠券列表
     *
     * @return 全部优惠券
     */
    @GetMapping("/api/admin/coupons")
    public Result<List<Coupon>> listCoupons() {
        return Result.success(couponService.listAll());
    }

    /**
     * 新增优惠券
     *
     * @param coupon 优惠券信息
     */
    @PostMapping("/api/admin/coupons")
    public Result<Void> createCoupon(@RequestBody Coupon coupon) {
        coupon.setCreatedAt(LocalDateTime.now());
        coupon.setUpdatedAt(LocalDateTime.now());
        couponService.save(coupon);
        return Result.success();
    }

    /**
     * 更新优惠券
     *
     * @param id     优惠券ID
     * @param coupon 更新内容
     */
    @PutMapping("/api/admin/coupons/{id}")
    public Result<Void> updateCoupon(@PathVariable Long id, @RequestBody Coupon coupon) {
        coupon.setId(id);
        coupon.setUpdatedAt(LocalDateTime.now());
        couponService.update(coupon);
        return Result.success();
    }

    /**
     * 删除优惠券
     *
     * @param id 优惠券ID
     */
    @DeleteMapping("/api/admin/coupons/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        couponService.delete(id);
        return Result.success();
    }

    /**
     * 获取 Banner 列表（管理端）
     *
     * @return Banner 列表
     */
    @GetMapping("/api/admin/banners")
    public Result<List<Banner>> listBanners() {
        return Result.success(storeService.listAllBanners());
    }

    /**
     * 新增 Banner
     *
     * @param banner Banner 信息
     */
    @PostMapping("/api/admin/banners")
    public Result<Void> createBanner(@RequestBody Banner banner) {
        storeService.saveBanner(banner);
        return Result.success();
    }

    /**
     * 更新 Banner
     *
     * @param id     Banner ID
     * @param banner 更新内容
     */
    @PutMapping("/api/admin/banners/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        storeService.updateBanner(banner);
        return Result.success();
    }

    /**
     * 删除 Banner
     *
     * @param id Banner ID
     */
    @DeleteMapping("/api/admin/banners/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        storeService.deleteBanner(id);
        return Result.success();
    }

    /**
     * 获取门店列表（管理端）
     *
     * @return 门店列表
     */
    @GetMapping("/api/admin/stores")
    public Result<List<Store>> listStores() {
        return Result.success(storeService.listStores());
    }

    /**
     * 新增门店
     *
     * @param store 门店信息
     */
    @PostMapping("/api/admin/stores")
    public Result<Void> createStore(@RequestBody Store store) {
        storeService.save(store);
        return Result.success();
    }

    /**
     * 更新门店
     *
     * @param id    门店ID
     * @param store 更新内容
     */
    @PutMapping("/api/admin/stores/{id}")
    public Result<Void> updateStore(@PathVariable Long id, @RequestBody Store store) {
        store.setId(id);
        storeService.update(store);
        return Result.success();
    }

    /**
     * 删除门店
     *
     * @param id 门店ID
     */
    @DeleteMapping("/api/admin/stores/{id}")
    public Result<Void> deleteStore(@PathVariable Long id) {
        storeService.delete(id);
        return Result.success();
    }
}
