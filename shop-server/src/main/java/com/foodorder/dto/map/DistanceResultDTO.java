package com.foodorder.dto.map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DistanceResultDTO {
    /** 直线距离，米 */
    private Integer distance;
    private String distanceText;
}
