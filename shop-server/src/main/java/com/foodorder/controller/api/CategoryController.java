package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.entity.Category;
import com.foodorder.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 小程序商品分类接口
 */
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取商品分类列表
     *
     * @param storeId 门店ID，可选，不传则返回全部分类
     * @return 分类列表（含图标、排序）
     */
    @GetMapping
    public Result<List<Category>> list(@RequestParam(required = false) Long storeId) {
        return Result.success(categoryService.listCategories(storeId));
    }
}
