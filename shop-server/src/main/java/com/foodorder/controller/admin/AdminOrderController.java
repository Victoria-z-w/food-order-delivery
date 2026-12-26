package com.foodorder.controller.admin;

import com.foodorder.common.BusinessException;
import com.foodorder.common.OrderStatus;
import com.foodorder.common.PageResult;
import com.foodorder.common.Result;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.service.OrderFlowService;
import com.foodorder.service.OrderService;
import com.foodorder.service.StaffAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 后台订单查询，以及按角色推进的履约接口。
 */
@RestController
@RequestMapping("/api/admin/orders")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderService orderService;
    private final OrderFlowService orderFlowService;
    private final StaffAccess staffAccess;

    @GetMapping
    public Result<PageResult<OrderDetailVO>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long storeId) {
        StaffAccess.Staff staff = staffAccess.current();
        Long riderId = null;
        if (staff.isRider()) {
            riderId = staff.getUser().getId();
            storeId = null;
        } else if (staff.boundStoreId() != null) {
            storeId = staff.boundStoreId();
        }
        return Result.success(orderService.pageOrders(page, size, status, storeId, riderId));
    }

    @GetMapping("/board")
    public Result<List<OrderDetailVO>> board(@RequestParam(required = false) Long storeId) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isKitchen() && !staff.isMerchant()) {
            throw new BusinessException(403, "无权查看出餐看板");
        }
        if (!staff.isPlatform()) {
            storeId = staff.getUser().getStoreId();
        }
        return Result.success(orderService.listByStatuses(storeId, null, List.of(
                OrderStatus.ACCEPTED.name(),
                OrderStatus.PREPARING.name(),
                OrderStatus.READY.name()
        )));
    }

    @GetMapping("/tasks")
    public Result<List<OrderDetailVO>> tasks(@RequestParam(required = false) Long storeId) {
        StaffAccess.Staff staff = staffAccess.current();
        if (!staff.isPlatform() && !staff.isRider()) {
            throw new BusinessException(403, "无权查看配送任务");
        }
        Long riderId = staff.isRider() ? staff.getUser().getId() : null;
        return Result.success(orderService.listByStatuses(storeId, riderId, List.of(
                OrderStatus.ASSIGNED.name(),
                OrderStatus.WAIT_PICKUP.name(),
                OrderStatus.DELIVERING.name(),
                OrderStatus.DELIVERED.name()
        )));
    }

    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        OrderDetailVO vo = orderService.getDetail(null, id);
        staffAccess.current().assertCanViewOrder(vo.getStoreId(), vo.getRiderId());
        return Result.success(vo);
    }

    @PostMapping("/{id}/accept")
    public Result<OrderDetailVO> accept(@PathVariable Long id) {
        return Result.success(orderFlowService.accept(id));
    }

    @PostMapping("/{id}/reject")
    public Result<OrderDetailVO> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.success(orderFlowService.reject(id, body.get("reason")));
    }

    @PostMapping("/{id}/cook/start")
    public Result<OrderDetailVO> startCook(@PathVariable Long id) {
        return Result.success(orderFlowService.startCooking(id));
    }

    @PostMapping("/{id}/cook/finish")
    public Result<OrderDetailVO> finishCook(@PathVariable Long id) {
        return Result.success(orderFlowService.finishCooking(id));
    }

    @PostMapping("/{id}/cook/issue")
    public Result<OrderDetailVO> cookIssue(@PathVariable Long id, @RequestBody Map<String, String> body) {
        return Result.success(orderFlowService.reportIssue(id, body.get("message")));
    }

    @PostMapping("/{id}/assign")
    public Result<OrderDetailVO> assign(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        return Result.success(orderFlowService.assignRider(id, body.get("riderId")));
    }

    @PostMapping("/{id}/rider/accept")
    public Result<OrderDetailVO> riderAccept(@PathVariable Long id) {
        return Result.success(orderFlowService.riderAccept(id));
    }

    @PostMapping("/{id}/rider/pickup")
    public Result<OrderDetailVO> riderPickup(@PathVariable Long id) {
        return Result.success(orderFlowService.riderPickup(id));
    }

    @PostMapping("/{id}/rider/deliver")
    public Result<OrderDetailVO> riderDeliver(@PathVariable Long id) {
        return Result.success(orderFlowService.riderDeliver(id));
    }
}
