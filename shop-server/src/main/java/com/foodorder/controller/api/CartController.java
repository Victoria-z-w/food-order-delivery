package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.CartRequest;
import com.foodorder.dto.response.CartItemVO;
import com.foodorder.service.CartService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 小程序购物车接口
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 获取当前用户购物车列表
     *
     * @return 购物车商品项列表（含价格、规格、库存）
     */
    @GetMapping
    public Result<List<CartItemVO>> list() {
        return Result.success(cartService.listCart(SecurityUtils.getCurrentUserId()));
    }

    /**
     * 添加商品到购物车（相同商品+SKU 自动合并）
     *
     * @param request 商品ID、SKU ID、数量
     * @return 购物车项
     */
    @PostMapping
    public Result<CartItemVO> add(@Valid @RequestBody CartRequest request) {
        return Result.success(cartService.addToCart(SecurityUtils.getCurrentUserId(), request));
    }

    /**
     * 更新购物车商品数量
     *
     * @param id   购物车项ID
     * @param body 包含 quantity 字段
     * @return 更新后的购物车项
     */
    @PutMapping("/{id}")
    public Result<CartItemVO> update(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        Integer quantity = body.get("quantity");
        return Result.success(cartService.updateQuantity(SecurityUtils.getCurrentUserId(), id, quantity));
    }

    /**
     * 删除购物车单项
     *
     * @param id 购物车项ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> remove(@PathVariable Long id) {
        cartService.removeItem(SecurityUtils.getCurrentUserId(), id);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping
    public Result<Void> clear() {
        cartService.clearCart(SecurityUtils.getCurrentUserId());
        return Result.success();
    }
}
