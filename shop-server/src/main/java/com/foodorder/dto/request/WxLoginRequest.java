package com.foodorder.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录请求（开发环境 mock）
 */
@Data
public class WxLoginRequest {

    @NotBlank(message = "code不能为空")
    private String code;
    private String nickname;
    private String avatar;
}
