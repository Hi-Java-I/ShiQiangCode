package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.request.bd.BdAccompanyUpdateReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface AssistantFeign {


    @ApiOperation("更新陪诊患者扫码绑定状态")
    @PostMapping("/inner/assistant/updateAccompanyPatientScanStatus")
    Result<Void> updateAccompanyPatientScanStatus(@RequestBody BdAccompanyUpdateReq bdAccompanyUpdateReq);

    @ApiOperation("根据患者ucId更新患者基础信息")
    @PostMapping("/inner/assistant/updatePatientBaseInfoByUcId")
    Result<Void> updatePatientBaseInfoByUcId(@RequestBody UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg);
}
