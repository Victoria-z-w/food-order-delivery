package com.foodorder.controller.admin;

import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理后台订单接口
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;

    /**
     * 分页查询订单
     *
     * @param page    页码
     * @param size    每页数量
     * @param status  订单状态
     * @param storeId 门店ID
     * @return 分页订单列表
     */
    @GetMapping
    public Result<PageResult<OrderDetailVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long storeId) {
        return Result.success(orderService.pageOrders(page, size, status, storeId));
    }

    /**
     * 获取订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getDetail(null, id));
    }

    /**
     * 更新订单状态（接单/制作/配送/完成/取消/退款）
     *
     * @param id   订单ID
     * @param body 包含 status 字段
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body) {
        orderService.updateStatus(id, body.get("status"));
        return Result.success();
    }
}
