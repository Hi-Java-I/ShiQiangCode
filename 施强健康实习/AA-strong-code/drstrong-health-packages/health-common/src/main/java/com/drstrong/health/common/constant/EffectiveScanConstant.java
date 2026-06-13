package com.drstrong.health.common.constant;

/**
 * @author liping
 * @version 1.0
 * @title EffectiveScanConstant
 * @description
 * @create 2024/5/10
 */
public class EffectiveScanConstant {

    /**
     * 扫码关联最优诊疗记录
     */
    public static final int SCAN_CODE_BIND_DEFAULT = 0;
    public static final int SCAN_CODE_BIND_BEST = 1;

    /**
     * 审核类型
     */
    public static final int SYSTEM_AUDIT = 0;
    public static final int DOCTOR_ASSISTANT_AUDIT = 1;

    /**
     * 审核触发操作类型
     */
    public static final int TRIGGER_TYPE_SCAN = 1;
    public static final int TRIGGER_TYPE_RECOM = 2;
    public static final int TRIGGER_TYPE_PATIENT_DISEASE = 3;
    public static final int TRIGGER_TYPE_ENSURE_RESERVE = 4;
    public static final int TRIGGER_TYPE_DOCTOR_ASSISTANT = 5;
    public static final int TRIGGER_TYPE_DEAL_DATA = 6;
    public static final int TRIGGER_TYPE_CUSTOM = 7;
    public static final int TRIGGER_TYPE_WRITE_OFF_CURE = 8;

    /**
     * 有效扫码
     */
    public static final int INEFFECTIVE = 0;
    public static final int EFFECTIVE = 1;
    public static final int INVALID = 2;

    /**
     * 新老患者标识：0-新患者，1-老患者
     */
    public static final int NEW_PATIENT = 0;
    public static final int OLD_PATIENT = 1;

    /**
     * 扫码类型：0-扫医生码，1-扫BD码
     */
    public static final int SCAN_SOURCE_TYPE_DOCTOR = 0;
    public static final int SCAN_SOURCE_TYPE_ASSISTANT = 1;

    /**
     * 触发有效扫码工单业务来源：1-扫码，2-问诊，3-诊疗记录上传
     */
    public static final int BUSINESS_SOURCE_SCAN = 1;
    public static final int BUSINESS_SOURCE_CURE_CONSULT = 2;
    public static final int BUSINESS_SOURCE_PATIENT_DISEASE = 3;


    /**
     * 有效扫码下拉框枚举：1-发起问诊，2-门诊病历，3-开具处方
     */
    public static final int SELSCT_CURE_CONSULT = 1;
    public static final int SELSCT_PATIENT_DISEASE = 2;
    public static final int SELSCT_RECOM = 3;

    /**
     * 扫码有效，无效，未生效原因常量类
     */
    public static final String SYSDEM_JUDGE = "系统判定";
    public static final String DOCTOR_ASSISTANT_JUDGE = "健管判定";
    public static final String NO_DIAGNOSIS_OR_RESERVE = "未上传诊断及复诊日期";
    public static final String PATIENT_DISEASE_NO_RESERVE = "诊疗记录无复诊时间";
    public static final String RESERVE_WAIT_FOR_DOCTOR = "复诊日期待医生确认";
    public static final String RESERVE_WAIT_FOR_PATIENT = "复诊日期待患者确认";
    public static final String NOT_NEED_RESERVE = "无需复诊";
    public static final String RESERVE_WAIT_FOR_DOCTOR_AND_OVER_DUE = "医生未确认复诊日期且超时";
    public static final String RESERVE_WAIT_FOR_PATIENT_AND_OVER_DUE = "患者未确认复诊日期且超时";
    public static final String OPERATION_INVALID_REASON_RECOM = "开方";
    public static final String OPERATION_INVALID_REASON_DISEASE = "上传诊疗记录";

    /**
     * 流程优先级
     * 4-未上传诊断及复诊日期
     * 3-诊疗记录无复诊时间
     * 2-复诊日期待医生确认
     * 1-复诊日期待患者确认
     * 0-判定有效/默认值
     */
    public static final int PROCESS_LEVEL_0 = 0;
    public static final int PROCESS_LEVEL_1 = 1;
    public static final int PROCESS_LEVEL_2 = 2;
    public static final int PROCESS_LEVEL_3 = 3;
    public static final int PROCESS_LEVEL_4 = 4;

    /**
     * 是否核销入参
     */
    public static final int WRITE_OFF_TYPE = 1;
    public static final int OTHER_WAY_TYPE = 0;

}
