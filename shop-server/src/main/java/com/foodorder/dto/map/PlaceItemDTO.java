package com.foodorder.dto.map;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PlaceItemDTO {
    private String id;
    private String title;
    private String address;
    private Double latitude;
    private Double longitude;
    private String province;
    private String city;
    private String district;
}
