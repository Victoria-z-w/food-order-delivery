package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.dto.request.AddressRequest;
import com.foodorder.entity.Address;
import com.foodorder.entity.User;
import com.foodorder.mapper.AddressMapper;
import com.foodorder.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 地址服务
 */
@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressMapper addressMapper;
    private final UserMapper userMapper;

    public List<Address> listAddresses(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getUpdatedAt));
    }

    @Transactional
    public Address createAddress(Long userId, AddressRequest request) {
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefault(userId);
        }
        Address address = new Address();
        BeanUtils.copyProperties(request, address);
        address.setUserId(userId);
        address.setIsDefault(Boolean.TRUE.equals(request.getIsDefault()) ? 1 : 0);
        address.setCreatedAt(LocalDateTime.now());
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.insert(address);
        syncUserPhoneIfDefault(userId, address);
        return address;
    }

    @Transactional
    public Address updateAddress(Long userId, Long id, AddressRequest request) {
        Address address = getUserAddress(userId, id);
        BeanUtils.copyProperties(request, address);
        if (Boolean.TRUE.equals(request.getIsDefault())) {
            clearDefault(userId);
            address.setIsDefault(1);
        }
        address.setUpdatedAt(LocalDateTime.now());
        addressMapper.updateById(address);
        syncUserPhoneIfDefault(userId, address);
        return address;
    }

    public void deleteAddress(Long userId, Long id) {
        Address address = getUserAddress(userId, id);
        addressMapper.deleteById(address.getId());
    }

    private Address getUserAddress(Long userId, Long id) {
        Address address = addressMapper.selectById(id);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        return address;
    }

    private void syncUserPhoneIfDefault(Long userId, Address address) {
        if (address.getIsDefault() != 1 || address.getPhone() == null || address.getPhone().isBlank()) {
            return;
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        user.setPhone(address.getPhone());
        user.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private void clearDefault(Long userId) {
        List<Address> list = addressMapper.selectList(new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId));
        for (Address a : list) {
            if (a.getIsDefault() == 1) {
                a.setIsDefault(0);
                addressMapper.updateById(a);
            }
        }
    }
}
