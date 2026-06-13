package com.naiterui.ehp.bs.patient.utils.message;

/**
 * @author gaoliangliang
 * @date 2019-06-24 12:22
 * @since 1.0.0
 */
public interface MessageConstant {
    /**
     * 用药设置模板ID
     */
    int TEMPLATEID_DRUGREMIND = 1;
    /**
     * 复购提醒模板ID
     */
    int TEMPLATEID_REVISIT = 2;
    /**
     * 用药闹钟模板ID
     */
    int TEMPLATEID_ALARMCLOCK = 3;
    /**
     * 用药闹钟保存信息
     */
    int TEMPLATEID_ALARMCLOCK_CONFIG = 4;
    /**
     * 推荐未购买提醒
     */
    int RECOMMEND_NOT_ORDER = 5;
    /**
     * 会话结束
     */
    int SESSION_FINISH = 6;
    /**
     * 处方作废
     */
    int TEMPLATEID_RCOM_INVALID = 7;
    /**
     * 处方未购提醒
     */
    int TEMPLATEID_RECOM_EXPIRY_NOTICE = 8;
    /**
     * 预约成功提醒
     */
    int TEMPLATEID_RESERVE_SUCCESS = 9;


    /**
     * 订单发货提醒
     */
    int ORDER_DELIVERY = 10;

    /**
     * 订单未购提醒
     */
    int ORDER_NO_BUY=11;

    /**
     * 医生排班或者公告发生改变
     */
    int DOCTOR_DETAIL=12;


    /**
     * 订单代付成功提醒
     */
    int ORDER_OTHERS_PAYMENT_SUCCESS = 13;

    /**
     * 预约取消提醒
     */
    int APPOINTMENT_CANCELLATION = 20;



    /**
     * 问诊订单代付成功提醒
     */
    int CURE_OTHERS_PAYMENT_SUCCESS = 14;

    String TARGET_URL_DRUGREMIND = "recom.drug.remind.wxurl";
    String TARGET_URL_REVISIT = "recom.drug.revisit.wxurl";

    /**
     * 检查单
     */
    int CHECKLIST=19;

    int ORDER_POSTSALE = 21;

    int ORDER_REFUND = 22;


    int BIND_DOCTOR = 24;


    int RESERVE_NOTICE = 25;

    int RESERVATION_CANCELLATION = 29;

    int APPLICATION_RESULT = 30;

    int RESERVATION_SUCCESSFUL = 31;

    int FOLLOW_UP_REMINDER = 32;

    int SCALE_NOT_FILL_REMINDER = 34;
}
