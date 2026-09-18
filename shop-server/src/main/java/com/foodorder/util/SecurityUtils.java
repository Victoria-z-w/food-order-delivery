package com.foodorder.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 安全上下文工具
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Long getCurrentUserId() {
        Long id = principalAsLong(SecurityContextHolder.getContext().getAuthentication());
        if (id != null) {
            return id;
        }
        throw new com.foodorder.common.BusinessException(401, "未登录");
    }

    public static Long getCurrentAdminId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            throw new com.foodorder.common.BusinessException(401, "未登录");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }
        throw new com.foodorder.common.BusinessException(401, "未登录");
    }

    private static Long principalAsLong(Authentication auth) {
        if (auth == null) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Number) {
            return ((Number) principal).longValue();
        }
        return null;
    }
}
