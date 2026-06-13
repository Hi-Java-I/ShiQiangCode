package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordDTO;
import com.drstrong.health.common.request.bd.BdSupplementMedicalRecordVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.EMR)
public interface IEmrFeignClient {


    /**
     * 补充诊疗记录bd无鉴权
     *
     * @param bdSupplementMedicalRecordDTO
     * @return
     */
    @PostMapping("/inner/offline/case/supplementMedicalRecordNotAuth")
    Result<BdSupplementMedicalRecordVO> supplementMedicalRecordNotAuth(@RequestBody BdSupplementMedicalRecordDTO bdSupplementMedicalRecordDTO);
}
