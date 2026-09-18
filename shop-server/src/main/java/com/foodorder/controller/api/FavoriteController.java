package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.entity.Product;
import com.foodorder.service.FavoriteService;
import com.foodorder.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序收藏接口
 */
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 获取收藏商品列表
     *
     * @return 收藏的商品列表
     */
    @GetMapping
    public Result<List<Product>> list() {
        return Result.success(favoriteService.listFavorites(SecurityUtils.getCurrentUserId()));
    }

    /**
     * 收藏商品
     *
     * @param productId 商品ID
     */
    @PostMapping("/{productId}")
    public Result<Void> add(@PathVariable Long productId) {
        favoriteService.addFavorite(SecurityUtils.getCurrentUserId(), productId);
        return Result.success();
    }

    /**
     * 取消收藏
     *
     * @param productId 商品ID
     */
    @DeleteMapping("/{productId}")
    public Result<Void> remove(@PathVariable Long productId) {
        favoriteService.removeFavorite(SecurityUtils.getCurrentUserId(), productId);
        return Result.success();
    }
}
