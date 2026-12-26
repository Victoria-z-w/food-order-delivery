package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.WxLoginRequest;
import com.foodorder.dto.response.LoginResponse;
import com.foodorder.entity.User;
import com.foodorder.service.AuthService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 小程序认证接口
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 微信登录（开发环境 mock）
     * 使用 code 模拟 openid，任意 code 均可登录/注册
     *
     * @param request 登录请求，包含微信 code、昵称、头像
     * @return JWT token 及用户信息
     */
    @PostMapping("/wx-login")
    public Result<LoginResponse> wxLogin(@Valid @RequestBody WxLoginRequest request) {
        return Result.success(authService.wxLogin(request));
    }

    /**
     * 退出登录，清除在线状态
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        authService.logout(SecurityUtils.getCurrentUserId());
        return Result.success();
    }
}
