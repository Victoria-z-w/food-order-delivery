package com.foodorder.dto.map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GeoResultDTO {
    private String province;
    private String city;
    private String district;
    private String address;
    private Double latitude;
    private Double longitude;
}
