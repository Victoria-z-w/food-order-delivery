package com.foodorder.controller.admin;

import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.entity.Category;
import com.foodorder.entity.Product;
import com.foodorder.entity.ProductSku;
import com.foodorder.service.CategoryService;
import com.foodorder.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理后台商品与分类接口
 */
@RestController
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    /**
     * 分页查询商品
     *
     * @param page       页码
     * @param size       每页数量
     * @param categoryId 分类ID
     * @param storeId    门店ID
     * @param status     状态
     * @return 分页商品列表
     */
    @GetMapping("/api/admin/products")
    public Result<PageResult<Product>> pageProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String categoryName) {
        return Result.success(productService.pageProducts(page, size, categoryId, storeId, status, keyword, categoryName));
    }

    /**
     * 获取商品详情
     *
     * @param id 商品ID
     * @return 商品详情
     */
    @GetMapping("/api/admin/products/{id}")
    public Result<?> getProduct(@PathVariable Long id) {
        return Result.success(productService.getDetail(id, null));
    }

    /**
     * 新增商品
     *
     * @param product 商品信息
     */
    @PostMapping("/api/admin/products")
    public Result<Void> createProduct(@RequestBody Product product) {
        product.setCreatedAt(LocalDateTime.now());
        product.setUpdatedAt(LocalDateTime.now());
        productService.save(product);
        return Result.success();
    }

    /**
     * 更新商品
     *
     * @param id      商品ID
     * @param product 更新内容
     */
    @PutMapping("/api/admin/products/{id}")
    public Result<Void> updateProduct(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        product.setUpdatedAt(LocalDateTime.now());
        productService.update(product);
        return Result.success();
    }

    /**
     * 删除商品
     *
     * @param id 商品ID
     */
    @DeleteMapping("/api/admin/products/{id}")
    public Result<Void> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }

    /**
     * 获取商品 SKU 列表
     *
     * @param productId 商品ID
     * @return SKU 列表
     */
    @GetMapping("/api/admin/products/{productId}/skus")
    public Result<List<ProductSku>> listSkus(@PathVariable Long productId) {
        return Result.success(productService.listSkus(productId));
    }

    /**
     * 新增商品 SKU
     *
     * @param productId 商品ID
     * @param sku       SKU 信息
     */
    @PostMapping("/api/admin/products/{productId}/skus")
    public Result<Void> createSku(@PathVariable Long productId, @RequestBody ProductSku sku) {
        sku.setProductId(productId);
        productService.saveSku(sku);
        return Result.success();
    }

    /**
     * 删除商品 SKU
     *
     * @param skuId SKU ID
     */
    @DeleteMapping("/api/admin/skus/{skuId}")
    public Result<Void> deleteSku(@PathVariable Long skuId) {
        productService.deleteSku(skuId);
        return Result.success();
    }

    /**
     * 获取分类列表（管理端）
     *
     * @param storeId 门店ID
     * @return 分类列表
     */
    @GetMapping("/api/admin/categories")
    public Result<List<Category>> listCategories(@RequestParam(required = false) Long storeId) {
        return Result.success(categoryService.listAll(storeId));
    }

    /**
     * 新增分类
     *
     * @param category 分类信息
     */
    @PostMapping("/api/admin/categories")
    public Result<Void> createCategory(@RequestBody Category category) {
        categoryService.save(category);
        return Result.success();
    }

    /**
     * 更新分类
     *
     * @param id       分类ID
     * @param category 更新内容
     */
    @PutMapping("/api/admin/categories/{id}")
    public Result<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        category.setId(id);
        categoryService.update(category);
        return Result.success();
    }

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    @DeleteMapping("/api/admin/categories/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
