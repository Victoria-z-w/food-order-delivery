package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.map.DistanceResultDTO;
import com.foodorder.dto.map.GeoResultDTO;
import com.foodorder.dto.map.PlaceItemDTO;
import com.foodorder.service.MapService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/map")
@RequiredArgsConstructor
public class MapController {

    private final MapService mapService;

    @GetMapping("/geocode")
    public Result<GeoResultDTO> geocode(@RequestParam String address) {
        return Result.success(mapService.geocode(address));
    }

    @GetMapping("/reverse-geocode")
    public Result<GeoResultDTO> reverseGeocode(
            @RequestParam double latitude,
            @RequestParam double longitude) {
        return Result.success(mapService.reverseGeocode(latitude, longitude));
    }

    @GetMapping("/distance")
    public Result<DistanceResultDTO> distance(
            @RequestParam double fromLatitude,
            @RequestParam double fromLongitude,
            @RequestParam double toLatitude,
            @RequestParam double toLongitude) {
        return Result.success(mapService.distance(fromLatitude, fromLongitude, toLatitude, toLongitude));
    }

    @GetMapping("/place-search")
    public Result<List<PlaceItemDTO>> placeSearch(
            @RequestParam String keyword,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude) {
        return Result.success(mapService.searchPlace(keyword, latitude, longitude));
    }
}
