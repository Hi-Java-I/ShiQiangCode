package com.drstrong.health.assistant.constants;

/**
 * @author liping
 * @since 2022/5/28
 */
public class HelpPatientStartConsultConstant {

    /**
     * 是否发送门诊病历: 0：不发送，1：发送
     */
    public static final int NOT_SEND_RECORD = 0;

    public static final int SEND_RECORD = 1;

    /**
     * 图文问诊
     */
    public static final int CONSULT_TYPE_PIC_WORDS = 0;

    /**
     * 免费问诊
     */
    public static final Long FREE_CURE_CONSULT = -1L;

    /**
     * 默认空的群聊id
     */
    public static final String DEFAULT_GROUPID = "0";

}
