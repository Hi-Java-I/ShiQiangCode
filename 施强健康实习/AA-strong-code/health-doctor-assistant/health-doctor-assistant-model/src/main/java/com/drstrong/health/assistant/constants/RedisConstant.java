package com.drstrong.health.assistant.constants;

import com.drstrong.health.common.utils.UserUtil;

public class RedisConstant {

    /**
     * 如果患者已经绑定医生，且又往导诊群发送消息，24小时内提示一次患者更换医助群咨询
     */
    public static final String LIMIT_PUSH_MEDICAL_GUIDE_MSG_2_PATIENT_PREFIX = "IM:MEDICAL:GUIDE:%d";
    public static final Integer LIMIT_PUSH_MEDICAL_GUIDE_MSG_2_PATIENT_HOURS = 24;

    public static final String EFFECTIVE_FOLLOWING_KEY = "DOCTOR_ASSISTANT:EFFECTIVE:FOLLOWING:";

    public static final Integer EFFECTIVE_FOLLOWING_EXPIRE = 24;

    public static final String LE_TAO_WORK_KEY = "LETAO:WORK:KEY:%s";

    /**
     * 医助自动休息时间
     */
    public static final String DA_AUTO_REST_TIME_KEY = "DA:AUTO:REST:TIME:KEY:%s";

    /**
     * 医助工单回滚信息
     */
    public static final String DA_WORK_ROLLBACK_INFO_KEY = "DA:WORK:ROLLBACK:INFO:KEY:%s-%s";

    /**
     * 医助发送短信
     */
    public static final String DOCTOR_ASSISTANT_SEND_SMS = "DA:SEND:SMS:KEY:%s";

    /**
     * 工单回滚锁
     */
    public static final String DA_WORK_ROLLBACK_LOCK_KEY = "DA:WORK:ROLLBACK:LOCK:KEY:%s";


    public static String getDaAutoRestTimeKey(Long ucUserId) {
        return String.format(DA_AUTO_REST_TIME_KEY, ucUserId);
    }

    public static String getDaWorkRollbackInfoKey(String erpId, Long workOrderId) {
        return String.format(DA_WORK_ROLLBACK_INFO_KEY, erpId, workOrderId);
    }

    public static String getLimitPushMedicalGuideMsg2PatientPrefix(Long patientId) {
        return String.format(LIMIT_PUSH_MEDICAL_GUIDE_MSG_2_PATIENT_PREFIX, patientId);
    }

    public static String getLeTaoWorkKey(String taskId) {
        return String.format(LE_TAO_WORK_KEY, taskId);
    }

    public static String getDoctorAssistantSendSms(Long ucUserId) {
        return String.format(DOCTOR_ASSISTANT_SEND_SMS, ucUserId);
    }

    public static String getAutoRollbackWorkOrderLockKey(Long workOrderId) {
        return String.format(DA_WORK_ROLLBACK_LOCK_KEY, workOrderId);
    }
}
