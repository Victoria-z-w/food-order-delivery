package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.dto.request.AdminLoginRequest;
import com.foodorder.dto.response.LoginResponse;
import com.foodorder.entity.AdminRole;
import com.foodorder.entity.AdminUser;
import com.foodorder.entity.OperationLog;
import com.foodorder.mapper.AdminRoleMapper;
import com.foodorder.mapper.AdminUserMapper;
import com.foodorder.mapper.OperationLogMapper;
import com.foodorder.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员认证服务
 */
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final OperationLogMapper operationLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(AdminLoginRequest request, HttpServletRequest httpRequest) {
        AdminUser admin = adminUserMapper.selectOne(
                new LambdaQueryWrapper<AdminUser>().eq(AdminUser::getUsername, request.getAccount()));
        if (admin == null || admin.getStatus() != 1) {
            throw new BusinessException(401, "账号不存在或已禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        AdminRole role = adminRoleMapper.selectById(admin.getRoleId());
        String roleCode = role != null ? role.getCode() : "STAFF";
        String token = jwtUtil.generateAdminToken(admin.getId(), roleCode);

        admin.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(admin);

        OperationLog log = new OperationLog();
        log.setAdminId(admin.getId());
        log.setAdminName(admin.getNickname());
        log.setModule("auth");
        log.setAction("login");
        log.setContent("管理员登录");
        log.setIp(httpRequest.getRemoteAddr());
        log.setCreatedAt(LocalDateTime.now());
        operationLogMapper.insert(log);

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", admin.getId());
        userInfo.put("username", admin.getUsername());
        userInfo.put("nickname", admin.getNickname());
        userInfo.put("role", roleCode);
        userInfo.put("roleName", role != null ? role.getName() : "");
        userInfo.put("storeId", admin.getStoreId());
        userInfo.put("phone", admin.getPhone());

        return LoginResponse.builder().token(token).userInfo(userInfo).build();
    }
}
