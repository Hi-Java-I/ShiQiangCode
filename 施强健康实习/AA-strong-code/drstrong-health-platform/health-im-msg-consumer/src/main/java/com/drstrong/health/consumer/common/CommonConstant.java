package com.drstrong.health.consumer.common;

/**
 * @description: 常量
 * @author: xushaohua
 * @date: 2021-9-10
 */
public class CommonConstant {

    /**
     * 响应成功
     */
    public static final int RESPONSE_SUCCESS = 0;

    /**
     * 施强环信管理员账号
     * 该常量字段已弃用，转至ImAdminEnum
     */
    @Deprecated
    public static final String EM_ADMIN = "stronghealthadmin";
    /**
     * 环信管理员默认账号
     * 该常量字段已弃用，转至ImAdminEnum
     */
    @Deprecated
    public static final String EM_SYSTEM_ADMIN = "admin";
    /**
     * 群组类型 -单聊
     */
    public static final String  CHAT_TYPE_SINGLE = "chat";

    /**
     * 患者消息AI标识
     */
    public static final String  AI_CAN_REPLY = "aiCanReply";
}
