package com.drstrong.health.assistant.remote.api.work;

import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.drstrong.health.common.constant.ServiceNameConstants;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/for-work-order-center/")
public interface WorkOrderCenterRemoteApi {

    @ApiOperation("查询工单列表")
    @PostMapping("/work-order/query/list")
    List<WorkOrderInfoResp> queryWorkOrderList(@RequestBody QueryWorkOrderListReq request);

}
