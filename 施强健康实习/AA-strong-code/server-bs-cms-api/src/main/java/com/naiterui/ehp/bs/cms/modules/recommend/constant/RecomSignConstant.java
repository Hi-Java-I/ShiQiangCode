package com.naiterui.ehp.bs.cms.modules.recommend.constant;


public class RecomSignConstant {

    /**
     * 正常
     */
    public static final int RECOM_SIGN_SUCCESS = 0;

    /**
     * 异常
     */
    public static final int RECOM_SIGN_EXCEPTION = 1;

    /**
     * 补签
     */
    public static final int RECOM_SIGN_RETRY = 2;

    /**
     * 处方待审核
     */
    public static final int RECOM_WAIT_AUDIT = 0;

    /**
     * 处方审核通过
     */
    public static final int RECOM_AUDIT_PASS = 1;

    /**
     * 处方发送状态
     */
    public static final int RECOM_FORCE_SEND = 2;

    /**
     * 待补签
     */
    public static final int RECOM_WAIT_RETRY_SIGN = 1;

    /**
     * 已补签
     */
    public static final int RECOM_ALREADY_RETRY_SIGN = 2;

}
