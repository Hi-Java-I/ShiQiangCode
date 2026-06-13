package com.drstrong.health.order.controller.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.request.CompensationPolicyRequest;
import com.drstrong.health.order.service.IOrderService;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/11/14 17:25
 */
@Slf4j
@RestController
@RequestMapping("/inner/order/")
public class InnerOrderPolicyController {
    @Resource
    private IOrderService orderService;

    @ApiOperation("补偿政策")
    @PostMapping("/compensationPolicy")
    public Result<Void> compensationPolicy(@RequestBody CompensationPolicyRequest request) {
        orderService.compensationPolicyByRequest(request);
        return Result.success();
    }

    @ApiOperation("补偿订单政策关联值 并触发埋点结算")
    @PostMapping("/compensationPolicyOrderRelation")
    public Result<Void> compensationPolicyOrderRelation(@RequestBody CompensationPolicyRequest request) {
        orderService.compensationPolicyOrderRelation(request);
        return Result.success();
    }

}
