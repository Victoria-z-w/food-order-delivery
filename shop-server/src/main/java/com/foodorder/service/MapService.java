package com.foodorder.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.foodorder.common.BusinessException;
import com.foodorder.config.TencentMapProperties;
import com.foodorder.dto.map.*;
import com.foodorder.util.GeoDistanceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MapService {

    private static final String GEOCODER_URL = "https://apis.map.qq.com/ws/geocoder/v1/";
    private static final String PLACE_SEARCH_URL = "https://apis.map.qq.com/ws/place/v1/search";

    private final TencentMapProperties tencentMapProperties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public GeoResultDTO geocode(String address) {
        requireKey();
        if (!StringUtils.hasText(address)) {
            throw new BusinessException("地址不能为空");
        }
        URI uri = UriComponentsBuilder.fromHttpUrl(GEOCODER_URL)
                .queryParam("address", address)
                .queryParam("key", tencentMapProperties.getKey())
                .build()
                .encode()
                .toUri();
        JsonNode root = getJson(uri);
        JsonNode location = root.path("result").path("location");
        double lat = location.path("lat").asDouble();
        double lng = location.path("lng").asDouble();
        JsonNode comp = root.path("result").path("address_components");
        return GeoResultDTO.builder()
                .latitude(lat)
                .longitude(lng)
                .province(textOrNull(comp.path("province")))
                .city(textOrNull(comp.path("city")))
                .district(textOrNull(comp.path("district")))
                .address(root.path("result").path("title").asText(address))
                .build();
    }

    public GeoResultDTO reverseGeocode(double latitude, double longitude) {
        requireKey();
        URI uri = UriComponentsBuilder.fromHttpUrl(GEOCODER_URL)
                .queryParam("location", latitude + "," + longitude)
                .queryParam("key", tencentMapProperties.getKey())
                .build()
                .encode()
                .toUri();
        JsonNode root = getJson(uri);
        JsonNode result = root.path("result");
        JsonNode comp = result.path("address_component");
        String recommend = textOrNull(result.path("formatted_addresses").path("recommend"));
        if (!StringUtils.hasText(recommend)) {
            recommend = result.path("address").asText("");
        }
        return GeoResultDTO.builder()
                .latitude(latitude)
                .longitude(longitude)
                .province(textOrNull(comp.path("province")))
                .city(textOrNull(comp.path("city")))
                .district(textOrNull(comp.path("district")))
                .address(recommend)
                .build();
    }

    public DistanceResultDTO distance(double fromLatitude, double fromLongitude,
                                      double toLatitude, double toLongitude) {
        int meters = (int) Math.round(GeoDistanceUtil.distanceMeters(
                fromLatitude, fromLongitude, toLatitude, toLongitude));
        return DistanceResultDTO.builder()
                .distance(meters)
                .distanceText(GeoDistanceUtil.formatDistanceText(meters))
                .build();
    }

    public List<PlaceItemDTO> searchPlace(String keyword, Double latitude, Double longitude) {
        requireKey();
        if (!StringUtils.hasText(keyword)) {
            return List.of();
        }
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(PLACE_SEARCH_URL)
                .queryParam("keyword", keyword)
                .queryParam("page_size", 10)
                .queryParam("key", tencentMapProperties.getKey());
        if (latitude != null && longitude != null) {
            builder.queryParam("boundary", String.format("nearby(%f,%f,5000,1)", latitude, longitude));
        } else {
            builder.queryParam("boundary", "region(全国,0)");
        }
        JsonNode root = getJson(builder.build().encode().toUri());
        List<PlaceItemDTO> list = new ArrayList<>();
        for (JsonNode item : root.path("data")) {
            JsonNode loc = item.path("location");
            list.add(PlaceItemDTO.builder()
                    .id(item.path("id").asText())
                    .title(item.path("title").asText())
                    .address(item.path("address").asText())
                    .latitude(loc.path("lat").asDouble())
                    .longitude(loc.path("lng").asDouble())
                    .province(textOrNull(item.path("ad_info").path("province")))
                    .city(textOrNull(item.path("ad_info").path("city")))
                    .district(textOrNull(item.path("ad_info").path("district")))
                    .build());
        }
        return list;
    }

    private static String textOrNull(JsonNode node) {
        if (node == null || node.isMissingNode() || node.isNull()) {
            return null;
        }
        String text = node.asText();
        return StringUtils.hasText(text) ? text : null;
    }

    private void requireKey() {
        if (!StringUtils.hasText(tencentMapProperties.getKey())) {
            throw new BusinessException(503, "腾讯地图 Key 未配置，请设置环境变量 TENCENT_MAP_KEY");
        }
    }

    private JsonNode getJson(URI uri) {
        try {
            HttpRequest request = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofMillis(tencentMapProperties.getTimeoutMs()))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new BusinessException(502, "腾讯地图服务请求失败");
            }
            JsonNode root = objectMapper.readTree(response.body());
            int status = root.path("status").asInt(-1);
            if (status != 0) {
                String msg = root.path("message").asText("腾讯地图接口错误");
                log.warn("Tencent map API error: status={}, message={}", status, msg);
                throw new BusinessException(502, msg);
            }
            return root;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Tencent map API timeout or network error", e);
            throw new BusinessException(504, "腾讯地图服务超时或网络异常");
        }
    }
}
