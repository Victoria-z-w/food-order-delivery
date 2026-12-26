package com.foodorder.dto.map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LocationDTO {
    private Double latitude;
    private Double longitude;
}
