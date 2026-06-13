package com.drstrong.health.assistant.constants;


public class ScheduleConstant {

    /**
     * 0-手动新增日程，1-复诊提醒日程，2-预约单日程
     */
    public static final int SCHEDULE_TYPE_HAND = 0;
    public static final int SCHEDULE_TYPE_REMINDER = 1;
    public static final int SCHEDULE_TYPE_RESERVATION= 2;

    /**
     * 日程处理类型，0-解绑、1-换绑、2-新增绑定
     */
    public static final int UN_BINDING = 0;
    public static final int REBINDING = 1;
    public static final int NEW_BINDING = 2;

    public static final Integer NO_DEL_FLAG = 0;
    public static final Integer YES_DEL_FLAG = 1;
    public static final Integer VALID = 0;


    public static final Integer INCR_AD_SCHEDULE_UNREAD_NUM = 1;
    public static final Integer DECR_AD_SCHEDULE_UNREAD_NUM = -1;
}
