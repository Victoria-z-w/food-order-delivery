package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.dto.request.CartRequest;
import com.foodorder.dto.response.CartItemVO;
import com.foodorder.entity.Cart;
import com.foodorder.entity.Product;
import com.foodorder.entity.ProductSku;
import com.foodorder.entity.Store;
import com.foodorder.mapper.CartMapper;
import com.foodorder.mapper.ProductMapper;
import com.foodorder.mapper.ProductSkuMapper;
import com.foodorder.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 购物车服务
 */
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;
    private final StoreMapper storeMapper;

    public List<CartItemVO> listCart(Long userId) {
        List<Cart> carts = cartMapper.selectList(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        List<CartItemVO> result = new ArrayList<>();
        for (Cart cart : carts) {
            result.add(toVO(cart));
        }
        return result;
    }

    @Transactional
    public CartItemVO addToCart(Long userId, CartRequest request) {
        validateProduct(userId, request.getProductId(), request.getSkuId(), request.getQuantity());
        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getProductId, request.getProductId());
        if (request.getSkuId() != null) {
            wrapper.eq(Cart::getSkuId, request.getSkuId());
        } else {
            wrapper.isNull(Cart::getSkuId);
        }
        Cart existing = cartMapper.selectOne(wrapper);
        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + request.getQuantity());
            existing.setUpdatedAt(LocalDateTime.now());
            cartMapper.updateById(existing);
            return toVO(existing);
        }
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setProductId(request.getProductId());
        cart.setSkuId(request.getSkuId());
        cart.setQuantity(request.getQuantity());
        cart.setCreatedAt(LocalDateTime.now());
        cart.setUpdatedAt(LocalDateTime.now());
        cartMapper.insert(cart);
        return toVO(cart);
    }

    public CartItemVO updateQuantity(Long userId, Long cartId, Integer quantity) {
        Cart cart = getUserCart(userId, cartId);
        validateProduct(userId, cart.getProductId(), cart.getSkuId(), quantity);
        cart.setQuantity(quantity);
        cart.setUpdatedAt(LocalDateTime.now());
        cartMapper.updateById(cart);
        return toVO(cart);
    }

    public void removeItem(Long userId, Long cartId) {
        Cart cart = getUserCart(userId, cartId);
        cartMapper.deleteById(cart.getId());
    }

    public void clearCart(Long userId) {
        cartMapper.delete(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }

    private Cart getUserCart(Long userId, Long cartId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车项不存在");
        }
        return cart;
    }

    private void validateProduct(Long userId, Long productId, Long skuId, int quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已停售，不能加入购物车");
        }
        Store store = storeMapper.selectById(product.getStoreId());
        if (store == null || store.getStatus() == null || store.getStatus() != 1) {
            throw new BusinessException("商家未营业，不能加入购物车");
        }
        List<Cart> mine = cartMapper.selectList(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
        for (Cart other : mine) {
            if (other.getProductId().equals(productId)) {
                continue;
            }
            Product otherProduct = productMapper.selectById(other.getProductId());
            if (otherProduct != null && !otherProduct.getStoreId().equals(product.getStoreId())) {
                throw new BusinessException("购物车已有其他商家的商品，请分开下单");
            }
        }
        if (product.getStock() < quantity) {
            throw new BusinessException("库存不足");
        }
        if (skuId != null) {
            ProductSku sku = productSkuMapper.selectById(skuId);
            if (sku == null || sku.getStock() < quantity) {
                throw new BusinessException("规格库存不足");
            }
        }
    }

    private CartItemVO toVO(Cart cart) {
        Product product = productMapper.selectById(cart.getProductId());
        BigDecimal price = product.getPrice();
        String skuName = null;
        if (cart.getSkuId() != null) {
            ProductSku sku = productSkuMapper.selectById(cart.getSkuId());
            if (sku != null) {
                price = sku.getPrice();
                skuName = sku.getSkuName() + ":" + sku.getSkuValues();
            }
        }
        return CartItemVO.builder()
                .id(cart.getId())
                .productId(cart.getProductId())
                .skuId(cart.getSkuId())
                .productName(product.getName())
                .productImage(product.getImage())
                .skuName(skuName)
                .price(price)
                .quantity(cart.getQuantity())
                .stock(product.getStock())
                .productStatus(product.getStatus())
                .build();
    }
}
