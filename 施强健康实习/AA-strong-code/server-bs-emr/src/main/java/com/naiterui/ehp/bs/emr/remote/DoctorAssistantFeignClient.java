package com.naiterui.ehp.bs.emr.remote;

import cn.strong.common.base.Result;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.common.constant.ServiceNameConstants;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = ServiceNameConstants.DOCTOR_ASSISTANT)
public interface DoctorAssistantFeignClient {

    @PostMapping("/inner/for-work-order-center/workOrder/query/queryByDoctorAndPatient")
    Result<List<WorkOrderInfoRespDto>> queryWorkOrderByDoctorAndPatient(@RequestBody QueryWorkOrderReq request);

}