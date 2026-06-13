package com.drstrong.health.message.service.sms.template;

import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.message.constants.SmsConstant;


/**
 * 短信消息推送类工厂
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/6/10
 */
public class SmsMessageServiceFactory {


    private SmsMessageServiceFactory() {
    }

    public static SmsTemplateService getByTemplateId(String templateId) {
        SmsTemplateService smsTemplateService = null;
        switch (templateId) {
            case SmsConstant.PATIENT_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(PatientNotice.class);
                break;
            case SmsConstant.PATIENT_TREATMENT_NOTICE_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(PatientTreatmentPlanNotice.class);
                break;
            case SmsConstant.NEW_PATIENT_INVITE_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(NewPatientInviteNotice.class);
                break;
            case SmsConstant.PATIENT_MEDICATION_ADVICE:
            case SmsConstant.PATIENT_TREATMENT_MEDICATION_SMS:
                smsTemplateService = SpringContextHolder.getBean(PatientMedicationAdviceNotice.class);
                break;
            case SmsConstant.NOTICE_PATIENT_VIEW_PRESCRIPTION_SMS:
                smsTemplateService = SpringContextHolder.getBean(PatientPreWaitBuyNotice.class);
                break;
            case SmsConstant.WOMEN_REACH_SMS:
                smsTemplateService = SpringContextHolder.getBean(WomenReachNotice.class);
                break;
            case SmsConstant.DOCTOR_CONSULT_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(DoctorConsultNotice.class);
                break;
            case SmsConstant.NOTICE_PATIENT_FOLLOWUP_TASK_SMS:
                smsTemplateService = SpringContextHolder.getBean(AiPatientFollowupTaskNotice.class);
                break;
            case SmsConstant.NOTICE_PATIENT_FOLLOWUP_REMIND_SMS:
                smsTemplateService = SpringContextHolder.getBean(AiPatientFollowupRemindNotice.class);
                break;
            case SmsConstant.NOTICE_PATIENT_SUPPLEMENT_SMS:
                smsTemplateService = SpringContextHolder.getBean(AiPatientSupplementNotice.class);
                break;
            case SmsConstant.NOTICE_PATIENT_UN_CONFIRM_SMS:
                smsTemplateService = SpringContextHolder.getBean(AiPatientUnConfirmNotice.class);
                break;
            case SmsConstant.PATIENT_APPLY_CONSULT_RESERVATION_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(PatientApplyConsultReservationNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_CONFIRM_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeConfirmNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_ADJUST_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeAdjustNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_PATIENT_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimePatientNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_DOCTOR_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeDoctorNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_LAST_MINUTE_PATIENT_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeLastMinutePatientNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_LAST_MINUTE_DOCTOR_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeLastMinuteDoctorNotice.class);
                break;
            case SmsConstant.PATIENT_APPLY_CONSULT_RESERVATION_NOTICE_NEW:
                smsTemplateService = SpringContextHolder.getBean(PatientApplyConsultReservationNoticeNew.class);
                break;
            case SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_CONFIRM_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(VideoConsultReservationTimeConfirmNotice.class);
                break;
            case SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_ADJUST_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(VideoConsultReservationTimeAdjustNotice.class);
                break;
            case SmsConstant.CONSULT_RESERVATION_TIME_DOCTOR_NOTICE_NEW:
                smsTemplateService = SpringContextHolder.getBean(ConsultReservationTimeDoctorNoticeNew.class);
                break;
            case SmsConstant.VIDEO_CONSULT_RESERVATION_TIME_PATIENT_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(VideoConsultReservationTimePatientNotice.class);
                break;
            case SmsConstant.VIDEO_CONSULT_START_NOTICE:
                smsTemplateService = SpringContextHolder.getBean(VideoConsultStartNotice.class);
                break;
            default:
                break;
        }
        return smsTemplateService;

    }
}
