package com.foodorder.dto.response;

import com.foodorder.entity.User;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;

/**
 * 管理后台用户列表项
 */
@Data
public class AdminUserVO {

    private Long id;
    private String nickname;
    private String avatar;
    /** 用户资料手机号，无则展示收货地址中的手机号 */
    private String phone;
    private Integer points;
    private Integer level;
    private LocalDateTime createdAt;

    public static AdminUserVO from(User user) {
        AdminUserVO vo = new AdminUserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }
}
