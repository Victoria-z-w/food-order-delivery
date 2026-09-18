package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.response.ProductDetailVO;
import com.foodorder.entity.Product;
import com.foodorder.service.ProductService;
import com.foodorder.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序商品接口
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 获取商品列表
     *
     * @param categoryId 分类ID，可选
     * @param storeId    门店ID，可选
     * @param tag        标签筛选（hot/new/recommend），可选
     * @return 商品列表
     */
    @GetMapping
    public Result<List<Product>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) String tag) {
        return Result.success(productService.listProducts(categoryId, storeId, tag));
    }

    /**
     * 获取商品详情（含 SKU 规格）
     *
     * @param id 商品ID
     * @return 商品详情及规格列表
     */
    @GetMapping("/{id}")
    public Result<ProductDetailVO> detail(@PathVariable Long id) {
        Long userId = null;
        try {
            userId = SecurityUtils.getCurrentUserId();
        } catch (Exception ignored) {
        }
        return Result.success(productService.getDetail(id, userId));
    }

    /**
     * 搜索商品
     *
     * @param keyword 搜索关键词
     * @param storeId 门店ID，可选
     * @return 匹配的商品列表
     */
    @GetMapping("/search")
    public Result<List<Product>> search(
            @RequestParam String keyword,
            @RequestParam(required = false) Long storeId) {
        return Result.success(productService.search(keyword, storeId));
    }
}
