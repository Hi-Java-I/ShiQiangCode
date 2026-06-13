package com.naiterui.ehp.bs.patient.utils;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

/**
 * 读取config.properties配置文件 并内置线程2分钟更新一次
 */
public class ConfigKeyUtil {

    // ----------------------------搜索服务url配置----------------------------//
    /** 搜索医生 **/
    public static final String DOCTOR_SEARCH_URL = "doctor.search.url";
    /** 搜索医院 **/
    public static final String HOSPITAL_SEARCH_URL = "hospital.search.url";

    // ----------------------------DM引流配置--------------------------------//
    /** 大白默认医师 **/
    public static final String NAITERUI_DOCTORS = "naiterui.doctors";
    /** b2c送券地址 **/
    public static final String B2C_COUPON_URL = "dm.b2c.coupon.url";

    // ---------------------------b2c同步手机号加密串------------------------------//
    /** 绑定手机号加密key **/
    public static final String BIND_PHONE_KEY = "bind.phone.key";

    // ---------------------------调用PHP给患者公众号推消息----------------------//
    public static final String SEND_FEE_MESSAGE_URL = "send.fee.message.url";
    /**
     * 优惠券信息：<code>SEND_COUPON_MESSAGE_URL</code>
     */
    public static final String SEND_COUPON_MESSAGE_URL = "send.coupon.message.url";

    // ----------------- 支付状态同步im ------------------------ //
    public static final String SESSION_PAID_IM = "im.session.paid";

    // ----------------- 发送支付私人助理消息 --------------------//
    public static final String SESSION_PAID_AD = "ad.session.paid";

    // ------------------ 调用推荐服务：患者够药申请列表接口 --------------//
    public static final String PATIENT_MEDICATION_TO_RECOMMEND = "tuijian.require.list.url";

    // ------------------ 调用医生端：患者答复随访 --------------//
    public static final String PATIENT_VISIT_ANSWER_TO_DOCTOR = "im.visit.answer";

    // ------------------ 调用IM,通知医生端：患者宣教阅读状态更改 --------------//
    public static final String PATIENT_EDUCATION_READ_STATUS = "im.education.read";

    // ------------------ 调用IM,开启会话 --------------//
    public static final String PATIENT_MESSAGE_CONSULT_TO_IM = "message.conuslt.im.url";

    // 线上诊室咨询订单信息查询地址
    public static final String CONSULTROOM_ORDER_QUERY = "consult.room.order.url";

    /**
     * 获取配置（字符串）
     * ConfigUtil.getString()
     * @Author mudou
     * @Date 2016年12月29日
     * @since cms-2.6.5
     * @param key
     * @return
     */
    public static String getString(String key) {
        try {
            return ConfigUtil.getString(key);
        } catch (java.util.MissingResourceException mre) {
            return "";
        }
    }

    /**
     * 获取配置（数字）
     * ConfigUtil.getInt()
     * @Author mudou
     * @Date 2016年12月29日
     * @since cms-2.6.5
     * @param key
     * @return
     */
    public static int getInt(String key) {
        try {
        	return ConfigUtil.getInt(key);
        } catch (java.util.MissingResourceException mre) {
        	return 0;
        }
    }
}