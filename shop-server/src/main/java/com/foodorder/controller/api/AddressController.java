package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.AddressRequest;
import com.foodorder.entity.Address;
import com.foodorder.service.AddressService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序收货地址接口
 */
@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    /**
     * 获取当前用户地址列表
     *
     * @return 地址列表（默认地址优先）
     */
    @GetMapping
    public Result<List<Address>> list() {
        return Result.success(addressService.listAddresses(SecurityUtils.getCurrentUserId()));
    }

    /**
     * 新增收货地址
     *
     * @param request 联系人、手机号、省市区、详细地址等
     * @return 新建的地址
     */
    @PostMapping
    public Result<Address> create(@Valid @RequestBody AddressRequest request) {
        return Result.success(addressService.createAddress(SecurityUtils.getCurrentUserId(), request));
    }

    /**
     * 更新收货地址
     *
     * @param id      地址ID
     * @param request 更新内容
     * @return 更新后的地址
     */
    @PutMapping("/{id}")
    public Result<Address> update(@PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return Result.success(addressService.updateAddress(SecurityUtils.getCurrentUserId(), id, request));
    }

    /**
     * 删除收货地址
     *
     * @param id 地址ID
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        addressService.deleteAddress(SecurityUtils.getCurrentUserId(), id);
        return Result.success();
    }
}
