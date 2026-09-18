package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.entity.User;
import com.foodorder.service.AuthService;
import com.foodorder.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 小程序用户接口
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final AuthService authService;

    /**
     * 获取当前登录用户资料
     *
     * @return 用户昵称、头像、积分、等级等信息
     */
    @GetMapping("/profile")
    public Result<User> profile() {
        return Result.success(authService.getProfile(SecurityUtils.getCurrentUserId()));
    }
}
