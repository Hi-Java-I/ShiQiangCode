package com.drstrong.health.order.controller.prescription;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.remote.api.order.OrderPrescriptionRemoteApi;
import com.drstrong.health.order.service.OrderPrescriptionInstanceService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/8/29 15:27
 * @ClassName: OrderPrescriptionRemoteController
 * @Description : 订单关联处方Controller
 */
@RestController
@RequestMapping("/inner/order/prescription")
@Slf4j
@Api(value = "订单关联处方对外提供通用接口")
public class OrderPrescriptionRemoteController implements OrderPrescriptionRemoteApi {

    @Resource
    private OrderPrescriptionInstanceService orderPrescriptionInstanceService;

    @Override
    public Result<Map<String, String>> queryParentInstanceSnByCompleteOrder(List<String> parentInstanceSnList) {
        return Result.success(orderPrescriptionInstanceService.queryParentInstanceSnByCompleteOrder(parentInstanceSnList));
    }
}
