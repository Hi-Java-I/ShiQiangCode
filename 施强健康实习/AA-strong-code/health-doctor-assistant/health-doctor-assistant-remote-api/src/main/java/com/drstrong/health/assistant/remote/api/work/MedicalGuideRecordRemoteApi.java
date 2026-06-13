package com.drstrong.health.assistant.remote.api.work;

import com.drstrong.health.assistant.model.dto.SaveMedicalGuideRecordDTO;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author huangpeng
 * @description MedicalGuideRecordRemoteApi
 * @since 2024/11/26
 */
@FeignClient(value = ServiceNameConstants.DOCTOR_ASSISTANT, path = "/inner/medicalGuideRecord")
public interface MedicalGuideRecordRemoteApi {

    @PostMapping("/insert")
    Result<Void> insert(@RequestBody SaveMedicalGuideRecordDTO saveMedicalGuideRecordDTO);
}
