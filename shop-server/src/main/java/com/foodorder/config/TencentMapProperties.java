package com.foodorder.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "tencent.map")
public class TencentMapProperties {

    /** WebService API Key，通过环境变量 TENCENT_MAP_KEY 注入 */
    private String key = "";

    /** 请求超时（毫秒） */
    private int timeoutMs = 5000;
}
