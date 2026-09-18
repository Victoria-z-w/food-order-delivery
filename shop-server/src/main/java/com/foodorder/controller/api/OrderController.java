package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.CreateOrderRequest;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.service.OrderService;
import com.foodorder.service.PointService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 小程序订单接口
 */
@Slf4j
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final PointService pointService;

    /**
     * 创建订单（后端重新计算价格，不信任前端金额）
     *
     * @param request 门店、配送方式、地址、优惠券、备注等
     * @return 订单详情
     */
    @PostMapping
    public Result<OrderDetailVO> create(@Valid @RequestBody CreateOrderRequest request) {
        return Result.success(orderService.createOrder(SecurityUtils.getCurrentUserId(), request));
    }

    /**
     * 获取当前用户订单列表
     *
     * @param status 订单状态筛选，可选
     * @return 订单列表
     */
    @GetMapping
    public Result<List<OrderDetailVO>> list(@RequestParam(required = false) String status) {
        return Result.success(orderService.listOrders(SecurityUtils.getCurrentUserId(), status));
    }

    /**
     * 获取订单详情
     *
     * @param id 订单ID
     * @return 订单详情及商品明细
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(orderService.getDetail(SecurityUtils.getCurrentUserId(), id));
    }

    /**
     * 取消订单（仅待支付状态可取消）
     *
     * @param id 订单ID
     * @return 更新后的订单
     */
    @PostMapping("/{id}/cancel")
    public Result<OrderDetailVO> cancel(@PathVariable Long id) {
        return Result.success(orderService.cancelOrder(SecurityUtils.getCurrentUserId(), id));
    }

    /**
     * 支付订单（开发环境 mock 支付，直接标记为已支付）
     *
     * @param id 订单ID
     * @return 支付后的订单（含积分奖励）
     */
    @PostMapping("/{id}/pay")
    public Result<OrderDetailVO> pay(@PathVariable Long id) {
        OrderDetailVO vo = orderService.payOrder(SecurityUtils.getCurrentUserId(), id);
        try {
            pointService.addOrderPoints(id);
        } catch (Exception e) {
            log.warn("订单积分发放失败 orderId={}", id, e);
        }
        return Result.success(vo);
    }

    /**
     * 确认收货/完成订单
     *
     * @param id 订单ID
     * @return 完成后的订单
     */
    @PostMapping("/{id}/confirm")
    public Result<OrderDetailVO> confirm(@PathVariable Long id) {
        return Result.success(orderService.confirmOrder(SecurityUtils.getCurrentUserId(), id));
    }
}
