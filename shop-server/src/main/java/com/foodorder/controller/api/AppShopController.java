package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.map.NearbyShopDTO;
import com.foodorder.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/app/shops")
@RequiredArgsConstructor
public class AppShopController {

    private final StoreService storeService;

    @GetMapping("/nearby")
    public Result<List<NearbyShopDTO>> nearby(
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(defaultValue = "10000") int radius) {
        return Result.success(storeService.listNearbyShops(latitude, longitude, radius));
    }
}
