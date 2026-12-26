package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.dto.request.WxLoginRequest;
import com.foodorder.dto.response.LoginResponse;
import com.foodorder.entity.User;
import com.foodorder.mapper.UserMapper;
import com.foodorder.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
            user.setStatus(1);
            user.setCreatedAt(LocalDateTime.now());
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.insert(user);
            pointService.getOrCreateAccount(user.getId());
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已禁用");
        }
        user.setLastActiveAt(LocalDateTime.now());
        user.setPoints(pointService.getOrCreateAccount(user.getId()).getCurrentPoints());
        userMapper.updateById(user);
        String token = jwtUtil.generateUserToken(user.getId());
        return LoginResponse.builder().token(token).userInfo(user).build();
    }

    /**
     * 已登录顾客每次请求时刷新活跃时间。账号被禁用时拒绝继续访问。
     */
    public void touchCustomer(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null || (user.getStatus() != null && user.getStatus() == 0)) {
            throw new BusinessException(403, "账号已禁用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (user.getLastActiveAt() != null && user.getLastActiveAt().isAfter(now.minusSeconds(30))) {
            return;
        }
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getLastActiveAt, now));
    }

    public void logout(Long userId) {
        userMapper.update(null, new LambdaUpdateWrapper<User>()
                .eq(User::getId, userId)
                .set(User::getLastActiveAt, null));
    }

    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPoints(pointService.getOrCreateAccount(userId).getCurrentPoints());
        return user;
    }

    /**
     * 保存用户自定义头像，返回更新后的资料。
     */
    public User updateAvatar(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择图片");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new BusinessException("图片不能超过 2MB");
        }
        String ext = avatarExtension(file.getContentType(), file.getOriginalFilename());
        User user = getProfile(userId);
        try {
            Path dir = Paths.get(System.getProperty("user.dir"), "uploads", "avatars");
            Files.createDirectories(dir);
            String filename = userId + "-" + System.currentTimeMillis() + ext;
            file.transferTo(dir.resolve(filename));
            user.setAvatar("/uploads/avatars/" + filename);
            user.setUpdatedAt(LocalDateTime.now());
            userMapper.updateById(user);
            return user;
        }
        catch (IOException e) {
            throw new BusinessException("头像保存失败");
        }
    }

    private String avatarExtension(String contentType, String originalName) {
        String type = contentType == null ? "" : contentType.toLowerCase();
        String name = originalName == null ? "" : originalName.toLowerCase();
        if (type.contains("png") || name.endsWith(".png")) {
            return ".png";
        }
        if (type.contains("webp") || name.endsWith(".webp")) {
            return ".webp";
        }
        if (type.contains("gif") || name.endsWith(".gif")) {
            return ".gif";
        }
        if (type.contains("jpeg") || type.contains("jpg") || name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return ".jpg";
        }
        throw new BusinessException("只支持 jpg、png、webp 图片");
    }
}
