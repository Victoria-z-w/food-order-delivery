package com.foodorder.dto.map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class NearbyShopDTO {
    private Long id;
    private String name;
    private String logo;
    private String address;
    private String province;
    private String city;
    private String district;
    private Double latitude;
    private Double longitude;
    private Integer distance;
    private String distanceText;
    private String businessHours;
    private Integer status;
}
