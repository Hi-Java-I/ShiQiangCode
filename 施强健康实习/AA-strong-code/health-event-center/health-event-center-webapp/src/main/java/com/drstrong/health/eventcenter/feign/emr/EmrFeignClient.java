package com.drstrong.health.eventcenter.feign.emr;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.AutoSupplementMedicalRecordMsg;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.EMR, url = "${feign.url.emr}")
public interface EmrFeignClient {

    @PostMapping(value = "/inner/mq/emr/autoSupplementMedicalRecord")
    @ApiOperation(value = "自动补充病历")
    void autoSupplementMedicalRecord(@RequestBody AutoSupplementMedicalRecordMsg autoSupplementMedicalRecordMsg);
}
