package com.drstrong.health.message.mq.constant;

/**
 * @author zws
 * 医生端消息推送模板
 * 消息类型+消息种类
 */
public class DoctorNoticePushContentTemplate {

    public static final String DYNAMIC_ID_CARD_EXPIRE = "您的认证身份证有效期剩余%d天，请及时更新。<font color='#3F64FF'><a href='{\"K\":\"identityCardExpire\"}'>点击进入备案页</a></font>。";

    public static final String DYNAMIC_AUTH_RECORD_DATA_SUCCESS = "您的修改申请已审核通过。";

    public static final String DYNAMIC_AUTH_RECORD_DATA_FAIL = "您的修改申请审核没有通过，原因如下：%s。";
}