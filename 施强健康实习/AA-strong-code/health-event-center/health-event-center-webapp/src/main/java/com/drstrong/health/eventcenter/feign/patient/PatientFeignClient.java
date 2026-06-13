package com.drstrong.health.eventcenter.feign.patient;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.patient.PatientProfileSaveOrUpdateMqMsg;
import com.drstrong.health.common.mq.patient.UpdatePatientBaseInfoMqMsg;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@FeignClient(name = ServiceNameConstants.PATIENT, url = "${feign.url.patient}")
public interface PatientFeignClient {

    @PostMapping(value = "/inner/mq/patient/weChatMessage")
    void weChatMessage(@RequestBody WeChatMqMsg weChatMqMsg);

    @PostMapping(value = "/inner/mq/patient/healthInfo3hCheck")
    void healthInfo3hCheck(@RequestBody HealthInfoCheckMqMsg healthInfoCheckMqMsg);

    @PostMapping(value = "/inner/mq/patient/healthInfoSecondDayCheck")
    void healthInfoSecondDayCheck(@RequestBody HealthInfoCheckMqMsg healthInfoCheckMqMsg);

    @PostMapping(value = "/inner/mq/patient/healthInfoBDWorkOrderCheck")
    void healthInfoBDWorkOrderCheck(@RequestBody FillHealthInfoMqMsg fillHealthInfoMqMsg);

    @PostMapping(value = "/inner/mq/patient/createFillHealthInfoWorkOrder")
    void createFillHealthInfoWorkOrder(@RequestBody FillHealthInfoMqMsg fillHealthInfoMqMsg);

    @PostMapping(value = "/inner/mq/patient/sendHealthInfo")
    void sendHealthInfo(@RequestBody SendHealthInfoMqMsg sendHealthInfoMqMsg);

    @PostMapping(value = "/inner/mq/patient/sendUpLoadInfo")
    void sendUpLoadInfo(@RequestBody WechatTextMessage wechatTextMessage);

    @PostMapping("/inner/mq/patient/deal-health-info-msg")
    void dealHealthInfoMsg(@RequestBody WechatTextMessage wechatTextMessage);

    @PostMapping("/inner/mq/patient/deal-improve-information-msg")
    void dealImproveInformationMsg(@RequestBody WechatTextMessage wechatTextMessage);

    @PostMapping("/inner/mq/patient/invite-pre-offline-msg")
    void invitePreOffLineMsg(@RequestBody InvitePreOffLineMqMsg invitePreOffLineMqMsg);

    @PostMapping("/inner/mq/patient/build-and-send-reserve-doctor-advice-remind-msg")
    void buildAndSendReserveDoctorAdviceRemindMsg(@RequestBody ReserveDoctorAdviceRemindMqMsg reserveDoctorAdviceRemindMqMsg);

    @PostMapping("/inner/mq/patient/send-reminder-template-msg")
    void sendReminderTemplateMsg(@RequestBody SendReminderTemplateMqMsg sendReminderTemplateMqMsg);

    @PostMapping("/inner/mq/patient/check-is-archive-msg")
    void checkIsArchiveMsg(CheckIsArchiveMqMsg checkIsArchiveMqMsg);

    @PostMapping(value = "/inner/mq/patient/handlePatientBacklog")
    void handlePatientBacklog(@RequestBody PatientBacklogMqMsg patientBacklogMqMsg);

    @PostMapping("/inner/mq/patient/update-base-info")
    Result<Void> updateBaseInfo(@RequestBody UpdatePatientBaseInfoMqMsg updatePatientBaseInfoMqMsg);

    @PostMapping(value = "/inner/mq/patient/noticeRecord/save")
    void handlePatientNoticeRecordSave(@RequestBody PatientNoticeRecordMqMsg patientBacklogMqMsg);

    @PostMapping(value = "/inner/mq/patient/profile/saveOrUpdate")
    void patientProfileSaveOrUpdate(@RequestBody PatientProfileSaveOrUpdateMqMsg msg);

    @PostMapping(value = "/inner/mq/patient/handlePatientBacklogTrace")
    Result<Void> handlePatientBacklogTrace(@RequestBody PatientBacklogTraceMqMsg patientBacklogTraceMqMsg);
}
