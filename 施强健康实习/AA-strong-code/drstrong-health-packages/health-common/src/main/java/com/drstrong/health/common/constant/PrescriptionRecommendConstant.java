package com.drstrong.health.common.constant;

public class PrescriptionRecommendConstant {

    /**
     * 处方种类：1 西药处方 2 中药处方
     */
    public static final Integer RECOM_TYPE_WESTERN = 1;
    public static final Integer RECOM_TYPE_CHINESE = 2;

    /**
     * 有效状态：0 无效 1 有效
     */
    public static final Integer EFFECTIVE_YES = 0;
    public static final Integer EFFECTIVE_NO = 1;

    /**
     * 来源 1：平台 ， 2：医生
     */
    public static final Integer PRESCRIPTION_SOURCE_PLATFORM = 1;
    public static final Integer PRESCRIPTION_SOURCE_DOCTOR = 2;

    /**
     * 是否使用过：1:使用过 0：未使用
     */
    public static final Integer USED_YES = 0;
    public static final Integer USED_NO = 1;

    /**
     * 审核类型(1:系统, 2:人工)
     */
    public static final Integer AUDIT_TYPE_SYSTEM = 1;
    public static final Integer AUDIT_TYPE_ARTIFICIAL = 2;

    /**
     * 审核人 系统
     */
    public static final String AUDIT_ROLE_SYSTEM = "系统";
    public static final String AUDIT_USER_ID_SYSTEM = "0";
    public static final String AUDIT_NAME_SYSTEM = "系统";

    /**
     * 使用  不使用  作废状态：0 正常 1 作废
     */
    public static final Integer STATUS_NORMAL = 0;
    public static final Integer STATUS_INVALID = 1;

    /**
     * OperateTypeEnum
     * 操作类型 1:新增 2:编辑 3:删除 4：使用 5：不使用 6：审核
     */
    public static final Integer OPERATE_TYPE_INSERT = 1;
    public static final Integer OPERATE_TYPE_UPDATE = 2;
    public static final Integer OPERATE_TYPE_DELETE = 3;
    public static final Integer OPERATE_TYPE_USE = 4;
    public static final Integer OPERATE_TYPE_UN_USE = 5;
    public static final Integer OPERATE_TYPE_AUDIT = 6;

    /**
     * 业务类型 4 推荐处方 1 协定方
     */
    public static final Integer BUSINESS_TYPE_RECOM = 4;
    public static final Integer BUSINESS_TYPE_PROTOCOL = 1;

    /**
     * 推荐处方审核通过系统通知文案
     */
    public static final String PRESCRIPTION_RECOM_AUDIT_PASS_NOTICE = "恭喜您的推荐方《%s》已通过审核！";

    public static final String DOCTOR_RECOM_PRESCRIPTION_LISTING_CONTENT = "%s的%s医生的%s已上架。";

    public static final String RECOM_PRESCRIPTION_LISTING_NOTIFICATION_TITLE = "推荐处方上架通知";

    public static final String RECOM_PRESCRIPTION_STATUS_CHANGE = "推荐处方状态变为%s,工单完成";

}
