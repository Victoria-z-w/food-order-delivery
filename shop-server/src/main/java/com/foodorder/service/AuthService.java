package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.dto.request.WxLoginRequest;
import com.foodorder.dto.response.LoginResponse;
import com.foodorder.entity.User;
import com.foodorder.mapper.UserMapper;
import com.foodorder.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 用户认证服务
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final PointService pointService;

    /**
     * 微信登录（开发环境 mock：code 即 openid）
     */
    public LoginResponse wxLogin(WxLoginRequest request) {
        String openid = "wx_" + request.getCode();
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getOpenid, openid));
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setNickname(StringUtils.hasText(request.getNickname()) ? request.getNickname() : "微信用户");
            user.setAvatar(request.getAvatar());
            user.setPoints(0);
            user.setLevel(1);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
            pointService.getOrCreateAccount(user.getId());
        }
        user.setPoints(pointService.getOrCreateAccount(user.getId()).getCurrentPoints());
        String token = jwtUtil.generateUserToken(user.getId());
        return LoginResponse.builder().token(token).userInfo(user).build();
    }

    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPoints(pointService.getOrCreateAccount(userId).getCurrentPoints());
        return user;
    }
}
