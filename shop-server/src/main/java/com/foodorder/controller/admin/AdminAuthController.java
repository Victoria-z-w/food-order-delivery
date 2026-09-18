package com.foodorder.controller.admin;

import com.foodorder.common.Result;
import com.foodorder.dto.request.AdminLoginRequest;
import com.foodorder.dto.response.LoginResponse;
import com.foodorder.service.AdminAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台认证接口
 */
@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    /**
     * 管理员登录（账号/密码/验证码 mock）
     * 默认账号 admin / admin123
     *
     * @param request 登录请求
     * @param httpRequest HTTP 请求（记录 IP）
     * @return JWT token 及管理员信息
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody AdminLoginRequest request,
                                       HttpServletRequest httpRequest) {
        return Result.success(adminAuthService.login(request, httpRequest));
    }
}
