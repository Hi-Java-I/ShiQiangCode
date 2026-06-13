package com.drstrong.health.consumer.constants;

public class RedisConstant {

    /**
     * 3分钟内不给患者微信推送普通消息
     */
    public static final String LIMIT_PUSH_MSG_2_PATIENT_PREFIX = "IM:WECHAT:%d";
    /**
     * 限制时间，单位秒
     */
    public static final Integer LIMIT_PUSH_MSG_2_PATIENT_SECONDS = 180;


    /**
     * 获取 3分钟内不给患者微信推送普通消息 key
     * @param patientId
     * @return
     */
    public static String getLimitPushMsg2PatientWeChatKey(Long patientId) {
        return String.format(LIMIT_PUSH_MSG_2_PATIENT_PREFIX, patientId);
    }
}
