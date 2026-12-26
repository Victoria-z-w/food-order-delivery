package com.foodorder.service;

import com.foodorder.common.BusinessException;
import com.foodorder.entity.AdminRole;
import com.foodorder.entity.AdminUser;
import com.foodorder.mapper.AdminRoleMapper;
import com.foodorder.mapper.AdminUserMapper;
import com.foodorder.util.SecurityUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 解析当前后台登录账号的角色，并校验门店 / 骑手数据范围。
 */
@Component
@RequiredArgsConstructor
public class StaffAccess {

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;

    public Staff current() {
        Long id = SecurityUtils.getCurrentAdminId();
        AdminUser user = adminUserMapper.selectById(id);
        if (user == null || user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(401, "账号不可用");
        }
        AdminRole role = adminRoleMapper.selectById(user.getRoleId());
        String code = role != null ? role.getCode() : "STAFF";
        return new Staff(user, code);
    }

    @Getter
    public static class Staff {
        private final AdminUser user;
        private final String role;

        public Staff(AdminUser user, String role) {
            this.user = user;
            this.role = role;
        }

        public boolean isPlatform() {
            return "SUPER_ADMIN".equals(role) || "ADMIN".equals(role);
        }

        public boolean isMerchant() {
            return "MERCHANT".equals(role) || "STORE_MANAGER".equals(role);
        }

        public boolean isKitchen() {
            return "KITCHEN".equals(role) || "STAFF".equals(role);
        }

        public boolean isRider() {
            return "RIDER".equals(role);
        }

        /** 商家、后厨绑定门店；平台和骑手不绑定 */
        public Long boundStoreId() {
            if (isPlatform() || isRider()) {
                return null;
            }
            return user.getStoreId();
        }

        public void assertStore(Long storeId) {
            if (isPlatform()) {
                return;
            }
            if (isRider()) {
                throw new BusinessException(403, "骑手不能处理门店订单");
            }
            if (user.getStoreId() == null || !user.getStoreId().equals(storeId)) {
                throw new BusinessException(403, "只能处理本店数据");
            }
        }

        public void assertCanViewOrder(Long storeId, Long riderId) {
            if (isPlatform()) {
                return;
            }
            if (isRider()) {
                if (riderId == null || !riderId.equals(user.getId())) {
                    throw new BusinessException(403, "只能查看分配给自己的配送任务");
                }
                return;
            }
            assertStore(storeId);
        }
    }
}
