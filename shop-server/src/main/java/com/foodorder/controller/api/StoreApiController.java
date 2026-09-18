package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.entity.Banner;
import com.foodorder.entity.Store;
import com.foodorder.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序 Banner 与门店接口
 */
@RestController
@RequiredArgsConstructor
public class StoreApiController {

    private final StoreService storeService;

    /**
     * 获取首页 Banner 轮播列表
     *
     * @return 启用的 Banner 列表（按排序）
     */
    @GetMapping("/api/banners")
    public Result<List<Banner>> banners() {
        return Result.success(storeService.listBanners());
    }

    /**
     * 获取门店列表
     *
     * @return 全部门店信息
     */
    @GetMapping("/api/stores")
    public Result<List<Store>> stores() {
        return Result.success(storeService.listStores());
    }

    /**
     * 获取门店详情
     *
     * @param id 门店ID
     * @return 门店信息
     */
    @GetMapping("/api/stores/{id}")
    public Result<Store> storeDetail(@PathVariable Long id) {
        return Result.success(storeService.getStore(id));
    }
}
