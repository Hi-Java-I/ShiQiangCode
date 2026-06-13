package com.drstrong.health.assistant.constants.docking;

public class DockingConstant {

    /**
     * 创建私聊工单事件,回复工单, 对应da_event 表中 event_id
     */
    public static final String CREATE_PRIVATE_CHAT_EVENT = "CreatePrivateChat";

    /**
     * 创建私聊工单事件,跟进工单, 对应da_event 表中 event_id
     */
    public static final String CREATE_PRIVATE_CHAT_TIME_OUT_EVENT = "CreatePrivateChatTimeOut";

    /**
     * 完成工单事件
     */
    public static final String FINISH_EVENT = "finishEvent";

    /**
     * 换绑bd事件
     */
    public static final String REMOVE_BD_EVENT = "removeBDEvent";

    /**
     * 绑定医助事件
     */
    public static final String BINDING_EVENT = "bindingEvent";

    /**
     * 更新记录表事件
     */
    public static final String UPDATERECORD_EVENT = "UpdateRecordEvent";

    /**
     * 创建私聊工单事件
     */
    public static final Integer LETAO_CREATE_PRIVATE_CHAT_EVENT = 1;

    /**
     * 完成工单事件
     */
    public static final Integer LETAO_FINISH_EVENT = 2;

    /**
     * 超时
     */
    public static final Integer LETAO_TIME_OUT_EVENT = 3;

    /**
     * 换绑bd事件
     */
    public static final Integer LETAO_REMOVE_BD_EVENT = 5;

    /**
     * 绑定
     */
    public static final Integer LETAO_BINDING_EVENT = 7;

    /**
     * 1001:BD私聊回复工单;1002:医助跟进工单;
     */
    public static final Integer LETAO_CREATE_PRIVATE_CHAT_TYPE = 1001;
    public static final Integer LETAO_CREATE_PRIVATE_CHAT_TIME_OUT_TYPE = 1002;
    /**
     * 发送者类型 ,0患者，1医生，6销售,7医生助手
     */
    public final static Integer  USER_PATIENT = 0;
    public final static Integer  USER_SALE = 6;
    public final static Integer  USER_ASSISTANT = 7;
    //优先级别
    public final static Integer  PRIORITY_REPLY = 2;
    public final static Integer  PRIORITY_FOLLOWUP = 1;

    public final static Integer TENANT_ID = 1;
    public final static Integer SHIFT_STATUS_WOKING_TO_REST = 1;
    public final static Integer SHIFT_STATUS_REST_TO_WORKING = 2;

    /**
     * condition_status 拼接-0
     */
    public static final String ZERO_SPLICE = "-0";
}
