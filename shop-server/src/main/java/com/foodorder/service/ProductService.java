package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodorder.common.BusinessException;
import com.foodorder.common.PageResult;
import com.foodorder.dto.response.ProductDetailVO;
import com.foodorder.entity.Category;
import com.foodorder.entity.Favorite;
import com.foodorder.entity.OrderItem;
import com.foodorder.entity.Product;
import com.foodorder.entity.ProductSku;
import com.foodorder.mapper.CategoryMapper;
import com.foodorder.mapper.FavoriteMapper;
import com.foodorder.mapper.OrderItemMapper;
import com.foodorder.mapper.ProductMapper;
import com.foodorder.mapper.ProductSkuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final OrderItemMapper orderItemMapper;

    public List<Product> listProducts(Long categoryId, Long storeId, String tag) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getMonthlySales);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (storeId != null) {
            wrapper.eq(Product::getStoreId, storeId);
        }
        if (StringUtils.hasText(tag)) {
            wrapper.like(Product::getTags, tag);
        }
        return productMapper.selectList(wrapper);
    }

    public ProductDetailVO getDetail(Long id, Long userId) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        ProductDetailVO vo = new ProductDetailVO();
        BeanUtils.copyProperties(product, vo);
        List<ProductSku> skus = productSkuMapper.selectList(
                new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, id));
        vo.setSkus(skus);
        if (userId != null) {
            long count = favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId).eq(Favorite::getProductId, id));
            vo.setFavorited(count > 0);
        }
        return vo;
    }

    public List<Product> search(String keyword, Long storeId) {
        String kw = keyword == null ? "" : keyword.trim();
        LambdaQueryWrapper<Category> categoryWrapper = new LambdaQueryWrapper<Category>()
                .like(Category::getName, kw);
        if (storeId != null) {
            categoryWrapper.eq(Category::getStoreId, storeId);
        }
        List<Long> categoryIds = categoryMapper.selectList(categoryWrapper).stream()
                .map(Category::getId)
                .toList();
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .and(w -> {
                    w.like(Product::getName, kw).or().like(Product::getDescription, kw);
                    if (!categoryIds.isEmpty()) {
                        w.or().in(Product::getCategoryId, categoryIds);
                    }
                })
                .orderByDesc(Product::getMonthlySales);
        if (storeId != null) {
            wrapper.eq(Product::getStoreId, storeId);
        }
        return productMapper.selectList(wrapper);
    }

    public PageResult<Product> pageProducts(int page, int size, Long categoryId, Long storeId, Integer status, String keyword, String categoryName) {
        Page<Product> p = new Page<>(page, size);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>().orderByDesc(Product::getCreatedAt);
        if (StringUtils.hasText(categoryName)) {
            LambdaQueryWrapper<Category> categoryWrapper = new LambdaQueryWrapper<Category>()
                    .eq(Category::getName, categoryName.trim());
            if (storeId != null) {
                categoryWrapper.eq(Category::getStoreId, storeId);
            }
            List<Long> categoryIds = categoryMapper.selectList(categoryWrapper).stream().map(Category::getId).toList();
            if (categoryIds.isEmpty()) {
                return new PageResult<>(List.of(), 0, page, size);
            }
            wrapper.in(Product::getCategoryId, categoryIds);
        } else if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (storeId != null) wrapper.eq(Product::getStoreId, storeId);
        if (status != null) wrapper.eq(Product::getStatus, status);
        if (keyword != null && !keyword.isBlank()) wrapper.like(Product::getName, keyword.trim());
        Page<Product> result = productMapper.selectPage(p, wrapper);
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    public void save(Product product) {
        productMapper.insert(product);
    }

    public void update(Product product) {
        productMapper.updateById(product);
    }

    public void delete(Long id) {
        Long sold = orderItemMapper.selectCount(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getProductId, id));
        if (sold != null && sold > 0) {
            throw new BusinessException("已经产生交易记录的商品不能直接删除，请改为停售");
        }
        productMapper.deleteById(id);
        productSkuMapper.delete(new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, id));
    }

    public List<ProductSku> listSkus(Long productId) {
        return productSkuMapper.selectList(new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, productId));
    }

    public void saveSku(ProductSku sku) {
        Product product = productMapper.selectById(sku.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (sku.getPriceDelta() != null) {
            sku.setPrice(product.getPrice().add(sku.getPriceDelta()));
        } else if (sku.getPrice() != null) {
            sku.setPriceDelta(sku.getPrice().subtract(product.getPrice()));
        } else {
            sku.setPriceDelta(BigDecimal.ZERO);
            sku.setPrice(product.getPrice());
        }
        if (sku.getIsDefault() == null) {
            sku.setIsDefault(0);
        }
        if (sku.getIsDefault() == 1) {
            ProductSku clear = new ProductSku();
            clear.setIsDefault(0);
            productSkuMapper.update(clear, new LambdaQueryWrapper<ProductSku>().eq(ProductSku::getProductId, product.getId()));
        }
        sku.setCreatedAt(java.time.LocalDateTime.now());
        sku.setUpdatedAt(java.time.LocalDateTime.now());
        productSkuMapper.insert(sku);
    }

    public void deleteSku(Long skuId) {
        productSkuMapper.deleteById(skuId);
    }
}
