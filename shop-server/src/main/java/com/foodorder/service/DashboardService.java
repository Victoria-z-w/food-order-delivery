package com.foodorder.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.foodorder.common.BusinessException;
import com.foodorder.common.PageResult;
import com.foodorder.dto.response.AdminUserVO;
import com.foodorder.dto.response.DashboardChartVO;
import com.foodorder.dto.response.DashboardStatsVO;
import com.foodorder.entity.Address;
import com.foodorder.entity.Order;
import com.foodorder.entity.OrderItem;
import com.foodorder.entity.User;
import com.foodorder.mapper.AddressMapper;
import com.foodorder.mapper.OrderItemMapper;
import com.foodorder.mapper.OrderMapper;
import com.foodorder.mapper.ProductMapper;
import com.foodorder.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 仪表盘与用户管理服务
 */
@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;

    public DashboardStatsVO getStats() {
        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = LocalDate.now().atTime(LocalTime.MAX);

        List<Order> todayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .between(Order::getCreatedAt, start, end));
        BigDecimal revenue = sumPayAmount(todayOrders.stream()
                .filter(o -> !"CANCELLED".equals(o.getStatus()))
                .toList());
        long todayUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .between(User::getCreatedAt, start, end));
        long pending = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, List.of("PAID", "ACCEPTED", "PREPARING")));
        long totalProducts = productMapper.selectCount(null);
        long totalUsers = userMapper.selectCount(null);

        return DashboardStatsVO.builder()
                .todayOrders((long) todayOrders.size())
                .todayRevenue(revenue)
                .todayUsers(todayUsers)
                .pendingOrders(pending)
                .totalProducts(totalProducts)
                .totalUsers(totalUsers)
                .recentOrders(latestOrders(8, true))
                .build();
    }

    public PageResult<AdminUserVO> pageUsers(int page, int size, String keyword) {
        Page<User> p = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>().orderByDesc(User::getCreatedAt);
        if (keyword != null && !keyword.isBlank()) {
            List<Long> userIdsByAddress = addressMapper.selectList(
                    new LambdaQueryWrapper<Address>().like(Address::getPhone, keyword))
                    .stream().map(Address::getUserId).distinct().toList();
            wrapper.and(w -> w.like(User::getNickname, keyword)
                    .or().like(User::getPhone, keyword)
                    .or(!userIdsByAddress.isEmpty(), x -> x.in(User::getId, userIdsByAddress)));
        }
        Page<User> result = userMapper.selectPage(p, wrapper);
        List<Long> userIds = result.getRecords().stream().map(User::getId).toList();
        Map<Long, String> addressPhones = loadAddressPhones(userIds);
        List<AdminUserVO> vos = result.getRecords().stream().map(user -> {
            AdminUserVO vo = AdminUserVO.from(user);
            if (vo.getPhone() == null || vo.getPhone().isBlank()) {
                vo.setPhone(addressPhones.get(user.getId()));
            }
            vo.setOnline(isOnline(user));
            return vo;
        }).toList();
        return new PageResult<>(vos, result.getTotal(), page, size);
    }

    public AdminUserVO getUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return null;
        }
        AdminUserVO vo = AdminUserVO.from(user);
        if (vo.getPhone() == null || vo.getPhone().isBlank()) {
            vo.setPhone(loadAddressPhones(List.of(id)).get(id));
        }
        vo.setOnline(isOnline(user));
        return vo;
    }

    public void updateUserStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态不正确");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    private boolean isOnline(User user) {
        if (user.getStatus() != null && user.getStatus() == 0) {
            return false;
        }
        return user.getLastActiveAt() != null
                && user.getLastActiveAt().isAfter(LocalDateTime.now().minusMinutes(5));
    }

    private Map<Long, String> loadAddressPhones(List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        List<Address> list = addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .in(Address::getUserId, userIds)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getUpdatedAt));
        Map<Long, String> map = new LinkedHashMap<>();
        for (Address address : list) {
            if (address.getPhone() != null && !address.getPhone().isBlank()) {
                map.putIfAbsent(address.getUserId(), address.getPhone());
            }
        }
        return map;
    }

    /**
     * 获取仪表盘图表数据：近7日营业额、订单状态分布、热销商品、最新订单
     */
    public DashboardChartVO getCharts(int days) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MM-dd");
        List<String> dates = new ArrayList<>();
        List<BigDecimal> revenues = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate day = LocalDate.now().minusDays(i);
            dates.add(day.format(fmt));
            LocalDateTime start = day.atStartOfDay();
            LocalDateTime end = day.atTime(LocalTime.MAX);
            List<Order> dayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .between(Order::getCreatedAt, start, end)
                    .ne(Order::getStatus, "CANCELLED"));
            revenues.add(sumPayAmount(dayOrders));
        }

        Map<String, Long> statusDist = new LinkedHashMap<>();
        List<String> statuses = List.of("COMPLETED", "PREPARING", "DELIVERING", "PENDING_PAYMENT", "CANCELLED", "PAID", "ACCEPTED");
        for (String s : statuses) {
            long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>().eq(Order::getStatus, s));
            if (count > 0) {
                statusDist.put(s, count);
            }
        }

        List<DashboardChartVO.HotProductVO> hotProducts = hotProductsByOrderedQuantity();

        List<DashboardChartVO.RecentOrderVO> recentOrders = latestOrders(8, false);

        return DashboardChartVO.builder()
                .dates(dates)
                .revenues(revenues)
                .orderStatusDistribution(statusDist)
                .hotProducts(hotProducts)
                .recentOrders(recentOrders)
                .build();
    }

    private List<DashboardChartVO.HotProductVO> hotProductsByOrderedQuantity() {
        List<Long> orderIds = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                        .notIn(Order::getStatus, List.of("CANCELLED", "REJECTED"))
                        .select(Order::getId))
                .stream().map(Order::getId).toList();
        if (orderIds.isEmpty()) {
            return List.of();
        }
        List<OrderItem> items = orderItemMapper.selectList(new LambdaQueryWrapper<OrderItem>()
                .in(OrderItem::getOrderId, orderIds));
        Map<String, Integer> quantityByName = new HashMap<>();
        Map<String, OrderItem> sampleByName = new HashMap<>();
        for (OrderItem item : items) {
            String name = item.getProductName() == null || item.getProductName().isBlank()
                    ? "未命名商品" : item.getProductName().trim();
            int quantity = item.getQuantity() == null ? 0 : item.getQuantity();
            quantityByName.merge(name, quantity, Integer::sum);
            sampleByName.putIfAbsent(name, item);
        }
        return quantityByName.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()))
                .limit(5)
                .map(entry -> {
                    OrderItem sample = sampleByName.get(entry.getKey());
                    return DashboardChartVO.HotProductVO.builder()
                            .id(sample.getProductId())
                            .name(entry.getKey())
                            .image(sample.getProductImage())
                            .monthlySales(entry.getValue())
                            .price(sample.getPrice())
                            .build();
                })
                .toList();
    }

    private List<DashboardChartVO.RecentOrderVO> latestOrders(int limit, boolean byUpdate) {
        Page<Order> recentPage = new Page<>(1, limit);
        orderMapper.selectPage(recentPage, new LambdaQueryWrapper<Order>()
                .orderByDesc(byUpdate ? Order::getUpdatedAt : Order::getCreatedAt));
        List<Order> recent = recentPage.getRecords();
        List<Long> userIds = recent.stream().map(Order::getUserId).filter(Objects::nonNull).distinct().toList();
        Map<Long, String> names = userIds.isEmpty()
                ? Map.of()
                : userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> {
                    String nickname = user.getNickname();
                    return nickname == null || nickname.isBlank() ? "顾客" : nickname;
                }, (a, b) -> a));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd HH:mm");
        return recent.stream()
                .map(order -> DashboardChartVO.RecentOrderVO.builder()
                        .id(order.getId())
                        .orderNo(order.getOrderNo())
                        .payAmount(order.getPayAmount())
                        .status(order.getStatus())
                        .createdAt(order.getCreatedAt() != null ? order.getCreatedAt().format(formatter) : "")
                        .updatedAt(order.getUpdatedAt() != null ? order.getUpdatedAt().format(formatter) : "")
                        .customerName(names.getOrDefault(order.getUserId(),
                                order.getContactName() == null || order.getContactName().isBlank() ? "顾客" : order.getContactName()))
                        .build())
                .toList();
    }

    private BigDecimal sumPayAmount(List<Order> orders) {
        return orders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
