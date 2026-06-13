package com.drstrong.health.cure.feign;

import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import com.drstrong.health.assistant.model.request.OperationRecordRequest;
import com.drstrong.health.assistant.model.response.subTask.AdSubTaskRecordResponse;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientDiseaseRequest;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.drstrong.health.cure.vo.patient.DiseaseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.List;

/**
 * @author liping
 * @since 2022/6/6
 */
@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface DoctorAssistantFeign {

    /**
     * 查询就医记录详情
     * @param operationRecordRequest
     * @return
     * @throws BusinessException
     */
    @PostMapping("/inner/doctor-assistant/save")
    Result<Void> doctorBacklogList(@RequestBody @Valid OperationRecordRequest operationRecordRequest);
}
