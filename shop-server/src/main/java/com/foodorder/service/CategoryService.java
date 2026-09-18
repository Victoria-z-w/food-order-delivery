package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.entity.Category;
import com.foodorder.mapper.CategoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public List<Category> listCategories(Long storeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort);
        if (storeId != null) {
            wrapper.eq(Category::getStoreId, storeId);
        }
        return categoryMapper.selectList(wrapper);
    }

    public Category getById(Long id) {
        return categoryMapper.selectById(id);
    }

    public void save(Category category) {
        categoryMapper.insert(category);
    }

    public void update(Category category) {
        categoryMapper.updateById(category);
    }

    public void delete(Long id) {
        categoryMapper.deleteById(id);
    }

    public List<Category> listAll(Long storeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort);
        if (storeId != null) {
            wrapper.eq(Category::getStoreId, storeId);
        }
        return categoryMapper.selectList(wrapper);
    }
}
