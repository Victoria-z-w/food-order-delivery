package com.foodorder.controller.api;

import com.foodorder.common.Result;
import com.foodorder.dto.request.CreateOrderRequest;
import com.foodorder.dto.response.OrderDetailVO;
import com.foodorder.service.OrderService;
import com.foodorder.service.PointService;
import com.foodorder.service.RefundService;
import com.foodorder.service.ReviewService;
import com.foodorder.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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
    private final RefundService refundService;
    private final ReviewService reviewService;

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
    public Result<OrderDetailVO> pay(@PathVariable Long id,
                                      @RequestParam(defaultValue = "false") boolean useCoupon) {
        OrderDetailVO vo = orderService.payOrder(SecurityUtils.getCurrentUserId(), id, useCoupon);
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

    /**
     * 申请退款。未支付订单请取消，不走退款。
     */
    @PostMapping("/{id}/refund")
    public Result<OrderDetailVO> refund(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        BigDecimal amount = body.get("amount") == null ? null : new BigDecimal(body.get("amount").toString());
        return Result.success(refundService.apply(
                SecurityUtils.getCurrentUserId(),
                id,
                body.get("reasonType") == null ? "OTHER" : body.get("reasonType").toString(),
                amount,
                body.get("description") == null ? null : body.get("description").toString()
        ));
    }

    @PostMapping("/{id}/refund/platform")
    public Result<OrderDetailVO> escalate(@PathVariable Long id) {
        return Result.success(refundService.escalate(SecurityUtils.getCurrentUserId(), id));
    }

    @PostMapping("/{id}/review")
    public Result<?> review(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        Integer productScore = Integer.valueOf(body.get("productScore").toString());
        Integer storeScore = Integer.valueOf(body.get("storeScore").toString());
        String content = body.get("content") == null ? "" : body.get("content").toString();
        return Result.success(reviewService.create(
                SecurityUtils.getCurrentUserId(), id, productScore, storeScore, content));
    }
}
