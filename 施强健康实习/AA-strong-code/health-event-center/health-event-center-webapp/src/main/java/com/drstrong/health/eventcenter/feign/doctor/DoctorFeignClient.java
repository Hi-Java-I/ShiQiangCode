package com.drstrong.health.eventcenter.feign.doctor;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.CommonMqMsg;
import com.drstrong.health.common.mq.DoctorAssistantMqMsg;
import com.drstrong.health.common.mq.ExpiredExitGroupMqMsg;
import com.drstrong.health.common.mq.GenericMessageMsg;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@FeignClient(name = ServiceNameConstants.DOCTOR, url = "${feign.url.doctor}")
public interface DoctorFeignClient {

    @PostMapping(value = "/inner/mq/doctor/curativeEffect")
    void curativeEffect(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/doctor/expireVisit")
    void expireVisit(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/doctor/returnVisit")
    void returnVisit(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/doctor/scaleConfirm")
    void scaleConfirm(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/doctor/expiredExitGroup")
    void expiredExitGroup(@RequestBody ExpiredExitGroupMqMsg expiredExitGroupMqMsg);

    @PostMapping(value = "/inner/mq/doctor/thirdPartyCallBackGenericMessage")
    Result<Void> thirdPartyCallBackGenericMessage(@RequestBody GenericMessageMsg message);

    @PostMapping(value = "/inner/mq/doctor/doctorTeamRead")
    void doctorTeamRead(@RequestBody CommonMqMsg mqMsg);
}
