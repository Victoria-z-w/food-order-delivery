package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.foodorder.dto.map.NearbyShopDTO;
import com.foodorder.entity.Banner;
import com.foodorder.entity.Store;
import com.foodorder.mapper.BannerMapper;
import com.foodorder.mapper.StoreMapper;
import com.foodorder.util.GeoDistanceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 门店与 Banner 服务
 */
@Service
@RequiredArgsConstructor
public class StoreService {

    private final StoreMapper storeMapper;
    private final BannerMapper bannerMapper;

    public List<Store> listStores() {
        return storeMapper.selectList(new LambdaQueryWrapper<Store>().orderByAsc(Store::getId));
    }

    public List<NearbyShopDTO> listNearbyShops(double latitude, double longitude, int radiusMeters) {
        int radius = radiusMeters > 0 ? radiusMeters : 10000;
        List<Store> stores = storeMapper.selectList(new LambdaQueryWrapper<Store>()
                .eq(Store::getStatus, 1)
                .orderByAsc(Store::getId));
        List<NearbyShopDTO> result = new ArrayList<>();
        for (Store store : stores) {
            if (store.getLatitude() == null || store.getLongitude() == null) {
                continue;
            }
            double storeLat = store.getLatitude().doubleValue();
            double storeLng = store.getLongitude().doubleValue();
            int distance = (int) Math.round(GeoDistanceUtil.distanceMeters(latitude, longitude, storeLat, storeLng));
            if (distance > radius) {
                continue;
            }
            result.add(NearbyShopDTO.builder()
                    .id(store.getId())
                    .name(store.getName())
                    .logo(null)
                    .address(store.getAddress())
                    .province(store.getProvince())
                    .city(store.getCity())
                    .district(store.getDistrict())
                    .latitude(storeLat)
                    .longitude(storeLng)
                    .distance(distance)
                    .distanceText(GeoDistanceUtil.formatDistanceText(distance))
                    .businessHours(store.getBusinessHours())
                    .status(store.getStatus())
                    .build());
        }
        result.sort(Comparator.comparingInt(NearbyShopDTO::getDistance));
        return result;
    }

    public Store getStore(Long id) {
        return storeMapper.selectById(id);
    }

    public void save(Store store) {
        storeMapper.insert(store);
    }

    public void update(Store store) {
        storeMapper.updateById(store);
    }

    public void delete(Long id) {
        storeMapper.deleteById(id);
    }

    public List<Banner> listBanners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getStatus, 1).orderByAsc(Banner::getSort));
    }

    public void saveBanner(Banner banner) {
        bannerMapper.insert(banner);
    }

    public void updateBanner(Banner banner) {
        bannerMapper.updateById(banner);
    }

    public void deleteBanner(Long id) {
        bannerMapper.deleteById(id);
    }

    public List<Banner> listAllBanners() {
        return bannerMapper.selectList(new LambdaQueryWrapper<Banner>().orderByAsc(Banner::getSort));
    }
}
