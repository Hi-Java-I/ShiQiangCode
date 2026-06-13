package com.naiterui.ehp.bs.patient.utils.constants;

import com.naiterui.ehp.bp.utils.lang.ConfigUtil;

/**
 * php微信消息地址常量

 * @Date:2018/10/31
 * @Time:10:09
 * @Version:V1.0
 */
public class PhpWXMessageConstant {

    /**
     * 检查预约消息推送地址
     */
    public static final String CHECKRESERVATION_URL = ConfigUtil.getString("check.reservation.url");
    public static final String CHENCK_REPORT_URL = ConfigUtil.getString("check.report.url");
    public static final String CHECKRESERVATION_KEY = "check";
    public static final String CHECKRESERVATION_TYPE = "check_java";

    public static final String QRCODE_MESSAGE_URL = ConfigUtil.getString("qrcode.message.url");


    /**
     * 模板id
     */
    public static final int CHECKRESERVATION_TEMPLATEID = 7;
    public static final int CHENCK_REPORT = 8;
    public static final int TEXT_CUSTOMER = 1;
    public static final int PICTEXT_CUSTOMER = 2;
    public static final int DOCTOR_ORDER = 3;

}
