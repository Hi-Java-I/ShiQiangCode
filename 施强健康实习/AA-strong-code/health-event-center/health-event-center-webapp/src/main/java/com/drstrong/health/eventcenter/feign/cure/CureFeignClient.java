package com.drstrong.health.eventcenter.feign.cure;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.*;
import com.drstrong.health.common.mq.workOrder.business.CureReserveChangeMqMsg;
import com.drstrong.health.common.mq.workOrder.business.SupplementMedicalRecordCreateMqMsg;
import com.drstrong.health.common.vo.cure.SyncCureOrderRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/8/1
 */
@FeignClient(name = ServiceNameConstants.CURE, url = "${feign.url.cure}")
public interface CureFeignClient {

    @PostMapping(value = "/inner/mq/cure/remindEvent")
    void remindEvent(@RequestBody ConsultRemindEventMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/remindEventNew")
    void remindEventNew(@RequestBody ConsultRemindEventMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/appointment2hNotContacted")
    void appointment2hNotContacted(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/cure/consult24hAutoClose")
    void consult24hAutoClose(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctor60mNoReply")
    void doctor60mNoReply(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctor60mNotReplyConsult")
    void doctor60mNotReplyConsult(@RequestBody DoctorAssistantMqMsg doctorAssistantMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctor60mNotReplyConsultToDa")
    void doctor60mNotReplyConsultToDa(@RequestBody CureNoReceptionMqMsg cureNoReceptionMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctorAcceptTimeout")
    void doctorAcceptTimeout(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctorAcceptTimeoutNew")
    void doctorAcceptTimeoutNew(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/doctorNotAcceptAfter47h")
    void doctorNotAcceptAfter47h(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/patient1hNoPaid")
    void patient1hNoPaid(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/patient24hNoPaid")
    void patient24hNoPaid(@RequestBody ConsultCureMqMsg consultCureMqMsg);

    @PostMapping(value = "/inner/mq/cure/patient24HourNotEvaluateConsult")
    void patient24HourNotEvaluateConsult(@RequestBody CommonMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/remindDelayMsg")
    void remindDelayMsg(@RequestBody ConsultRemindMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/servicePack24hNoPaid")
    void servicePack24hNoPaid(@RequestBody ServicePackMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/servicePack30daysReset")
    void servicePack30daysReset(@RequestBody ServicePackMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/servicePackExpired")
    void servicePackExpired(@RequestBody ServicePackMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/payCallbackBind")
    void payCallbackBind(@RequestBody ConsultNotifyPayMsg msg);

    @PostMapping(value = "/inner/mq/cure/loginMedicalGuide")
    void loginMedicalGuide(@RequestBody LoginMedicalGuideMqMsg msg);

    @PostMapping(value = "/inner/mq/cure/noReceptionCheck")
    void noReceptionCheck(@RequestBody CureNoReceptionMqMsg msg);

    @GetMapping("/inner/mq/cure/syncConsultRecord")
    void syncConsultRecord(@RequestBody SyncCureOrderRequest syncCureOrderRequest);

    @PostMapping("/inner/mq/cure/cancelReserve")
    void cancelReserve(@RequestBody ConsultCureWriteOffMqMsg msg);

    @PostMapping("/inner/mq/cure/sendLeTaoTaskRemote")
    void sendLeTaoTaskRemote(@RequestBody LeTaoTaskRemoteMqMsg msg);

    @PostMapping("/inner/mq/cure/supplementMedicalRecord")
    void supplementMedicalRecord(@RequestBody SupplementMedicalRecordCreateMqMsg message);

    @PostMapping("/inner/mq/cure/effectiveScanCode")
    void effectiveScanCode(@RequestBody EffectiveScanCodeCreateCheckMqMsg message);

    @PostMapping("/inner/mq/cure/checkPatientDiseaseAndCreateEffectiveScanCode")
    void checkPatientDiseaseAndCreateEffectiveScanCode(@RequestBody ScanCheckPatientDiseaseMqMsg message);

    @PostMapping("/inner/mq/cure/sendSendOfficialAccountMessage")
    void sendSendOfficialAccountMessage(SendOfficialAccountListMqMsg message);

    @PostMapping("/inner/mq/cure/sendUnconfirmedAppointmentSms")
    void sendUnconfirmedAppointmentSms(SendCureSmsMqSms message);

    @PostMapping(value = "/inner/mq/cure/syncConsultTimes")
    void syncConsultTimes(@RequestBody ReduceConsultTimesMqMsg reduceConsultTimesMqMsg);

    @PostMapping("/inner/mq/cure/autoConfirmFollowupDate")
    void autoConfirmFollowupDate(@RequestBody AutoConfirmFollowupDateMsg autoConfirmFollowupDateMsg);

    @PostMapping(value = "/inner/mq/cure/triggerDoctorPhoneConsultTimer")
    void triggerDoctorPhoneConsultTimer(@RequestBody DoctorPhoneConsultTimerMsg msg);

    @PostMapping(value = "/inner/mq/cure/consultReservationRemind")
    void consultReservationRemind(@RequestBody ConsultReservationInfoMqMsg msg);
}
