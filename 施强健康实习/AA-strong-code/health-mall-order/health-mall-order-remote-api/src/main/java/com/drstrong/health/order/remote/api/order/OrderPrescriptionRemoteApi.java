package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.Result;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/8/29 15:26
 * @ClassName: OrderPrescriptionRemoteApi
 * @Description : 订单关联处方相关远程API
 */
@FeignClient(value = "health-mall-order", path = "/inner/order/prescription")
public interface OrderPrescriptionRemoteApi {

    @ApiOperation("查询订单已签收的处方父SN（最大签收时间）")
    @PostMapping("/queryParentInstanceSnByCompleteOrder")
    Result<Map<String, String>> queryParentInstanceSnByCompleteOrder(@RequestBody List<String> parentInstanceSnList);
}
