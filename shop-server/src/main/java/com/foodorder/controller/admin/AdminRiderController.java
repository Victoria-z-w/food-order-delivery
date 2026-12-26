package com.foodorder.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.common.BusinessException;
import com.foodorder.common.Result;
import com.foodorder.entity.AdminRole;
import com.foodorder.entity.AdminUser;
import com.foodorder.mapper.AdminRoleMapper;
import com.foodorder.mapper.AdminUserMapper;
import com.foodorder.service.StaffAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 骑手账号。配送由商家从在线骑手中人工分配。
 */
@RestController
@RequestMapping("/api/admin/riders")
@RequiredArgsConstructor
public class AdminRiderController {

    private final AdminUserMapper adminUserMapper;
    private final AdminRoleMapper adminRoleMapper;
    private final StaffAccess staffAccess;

    @GetMapping
    public Result<List<Map<String, Object>>> list(@RequestParam(defaultValue = "false") boolean onlineOnly) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isMerchant()) {
            throw new BusinessException(403, "无权查看骑手");
        }
        AdminRole role = adminRoleMapper.selectOne(new LambdaQueryWrapper<AdminRole>().eq(AdminRole::getCode, "RIDER"));
        if (role == null) {
            return Result.success(List.of());
        }
        LambdaQueryWrapper<AdminUser> wrapper = new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getRoleId, role.getId())
                .eq(AdminUser::getStatus, 1);
        if (onlineOnly) {
            wrapper.and(w -> w.eq(AdminUser::getWorkStatus, "ONLINE").or().isNull(AdminUser::getWorkStatus));
        }
        List<Map<String, Object>> list = adminUserMapper.selectList(wrapper).stream().map(this::toView).toList();
        return Result.success(list);
    }

    @PutMapping("/work-status")
    public Result<Map<String, Object>> updateWorkStatus(@RequestBody Map<String, String> body) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isRider() && !staff.isPlatform()) {
            throw new BusinessException(403, "只有骑手可以切换工作状态");
        }
        String workStatus = body.get("workStatus");
        if (!"ONLINE".equals(workStatus) && !"OFFLINE".equals(workStatus)) {
            throw new BusinessException("工作状态只能是 ONLINE 或 OFFLINE");
        }
        AdminUser user = staff.getUser();
        user.setWorkStatus(workStatus);
        adminUserMapper.updateById(user);
        return Result.success(toView(user));
    }

    private Map<String, Object> toView(AdminUser user) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", user.getId());
        map.put("username", user.getUsername());
        map.put("nickname", user.getNickname());
        map.put("phone", user.getPhone());
        map.put("workStatus", user.getWorkStatus() == null ? "ONLINE" : user.getWorkStatus());
        map.put("status", user.getStatus());
        return map;
    }
}
