package com.foodorder.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PointAdjustRequest {

    @NotNull(message = "积分数量不能为空")
    @Min(value = 1, message = "积分必须大于0")
    private Integer points;

    @Size(max = 255, message = "备注过长")
    private String remark;
}
