package com.naiterui.ehp.bs.emr.remote.plus;

import cn.strong.letao.work.order.model.request.query.QueryWorkOrderReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.naiterui.ehp.bs.emr.remote.DoctorAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class DoctorAssistantFeignPlus {

    @Resource
    private DoctorAssistantFeignClient doctorAssistantFeignClient;

    public List<WorkOrderInfoRespDto> queryWorkOrderByDoctorAndPatient(QueryWorkOrderReq request) {
        log.info("queryWorkOrderByDoctorAndPatient request:{}", request);
        try {
            cn.strong.common.base.Result<List<WorkOrderInfoRespDto>> result = doctorAssistantFeignClient.queryWorkOrderByDoctorAndPatient(request);
            if (result != null && result.getData() != null) {
                return result.getData();
            }
        } catch (Exception e) {
            log.error("[DoctorAssistant服务调用异常:workOrderCenterRemoteApi.queryWorkOrderByDoctorAndPatient]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
        return new ArrayList<>();
    }

}
