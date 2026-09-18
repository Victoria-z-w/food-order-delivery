package com.foodorder.dto.response;

import lombok.Data;

@Data
public class PointsSummaryVO {

    private Integer currentPoints;
    private Integer totalPoints;
    private Integer usedPoints;
    private Integer todayEarned;
    private Integer exchangeCount;
}
