package com.naiterui.ehp.bs.emr.vo.healtharchives.constant;

/**
 * @Author zkp
 * @Date 2022/6/10 17:03
 * 健康档案常量
 **/
public class HealthArchivesConstants {


    public static final int YES = 1;
    public static final int NO = 0;

    public static final int RECOM_TYPE_WEST = 1;
    public static final int RECOM_TYPE_CHINESE = 2;
    /**
     * 用户角色
     */
    public static final int ACCOUNT_TYPE_PATIENT = 1;
    public static final int ACCOUNT_TYPE_DOCTOR = 2;
    public static final int ACCOUNT_TYPE_ASSISTANT = 3;
    public static final int ACCOUNT_TYPE_DOCTOR_ASSISTANT = 4;
    public static final int ACCOUNT_TYPE_CMS = 6;
    public static final int ACCOUNT_TYPE_DOCTOR_HELPER=7;


    /**
     * 线下病历 诊断、药品上限
     *
     */
    public static final int OFFLINE_LIMIT = 10;

    /**
     * 病历类型：带处方病历、普通病历
     */
    public static final int CASE_TYPE_COMMON = 4;
    public static final int CASE_TYPE_PRESCRIPTION = 7;


    /**
     * 线下病历不参加活动
     */
    public static final long OFFLINE_NO_ACTIVITY = 0;
    /**
     * 医助端不参加活动兼容处理
     */
    public static final long OFFLINE_NO_ACTIVITY_BACK = -1;
    public static final String OFFLINE_NO_ACTIVITY_STR = "不参与活动";

    /**
     * 诊断类型：西医、中医、自定义
     */
    public static final int DIAGNOSIS_TYPE_WEST = 1;
    public static final int DIAGNOSIS_TYPE_CHINESE = 2;
    public static final int DIAGNOSIS_TYPE_CUSTOMIZE = 3;
    public static final String DIAGNOSIS_JOIN_STR = "；";
    public static final String EMPTY_STR = "";


    /**
     * 上传线下病历类型
     */
    public static final int OPERATE_TYPE_DOCTOR_UPLOAD =1;
    public static final int OPERATE_TYPE_DOCTOR_OFFLINE_OBSERVATION =2;
    public static final int OPERATE_TYPE_PATIENT_UPLOAD =3;
    public static final int OPERATE_TYPE_PATIENT_DESCRIPTION =4;
    public static final int OPERATE_TYPE_DOCTOR_ASSISTANT_UPLOAD =5;
    public static final int OPERATE_TYPE_ASSISTANT_UPLOAD =6;
    public static final int OPERATE_TYPE_ASSISTANT_FILE =7;
    public static final int OPERATE_TYPE_DOCTOR_UPLOAD_FOLLOWUP = 8;
    public static final int OPERATE_TYPE_ASSISTANT_UPLOAD_FOLLOWUP = 9;
    public static final int OPERATE_TYPE_DOCTOR_HELPER_UPLOAD = 10;

    /**
     * 主题
     */
    public static final String THEME_HEALTH_INFORMATION = "健康信息";
    public static final String THEME_ONLINE_CASE = "线上病历";
    public static final String THEME_PRESCRIPTION = "中西药处方";
    public static final String THEME_HEALTH_PRESCRIPTION = "健康辅助方";
    public static final String THEME_OFFLINE_CASE = "线下病历";
    public static final String THEME_SURVEY = "随访量表";
    public static final String THEME_CHECKLIST = "检查表单";
    public static final String THEME_COMMUNICATION_SUMMARY = "沟通小结";


    /**
     * 动作
     */
    public static final String ACTION_AUDIT = "编辑";
    public static final String ACTION_ADD = "添加";
    public static final String ACTION_ISSUE = "开具";
    public static final String ACTION_UPLOAD = "上传";
    public static final String ACTION_PUSH = "推送";
    public static final String ACTION_COMMIT = "提交";
    public static final String ACTION_INPUT = "录入";


    /**
     * 展示内容
     */
    public static final String CONTENT_BASE_INFO = "完善了基本资料";
    public static final String CONTENT_HEALTH_INFORMATION = "完善了健康信息";
    public static final String CONTENT_ONLINE_CASE = "了线上病历";
    public static final String CONTENT_WEST_PRESCRIPTION = "了西药处方";
    public static final String CONTENT_CHINESE_PRESCRIPTION = "了中药处方";
    public static final String CONTENT_HEALTH_PRESCRIPTION = "了健康辅助方";
    public static final String CONTENT_OFFLINE_CASE = "了线下病历";
    public static final String CONTENT_SURVEY = "[%s]";
    public static final String CONTENT_CHECKLIST = "了检查单";
    public static final String CONTENT_COMMUNICATION_SUMMAR = "了沟通小结";

}
