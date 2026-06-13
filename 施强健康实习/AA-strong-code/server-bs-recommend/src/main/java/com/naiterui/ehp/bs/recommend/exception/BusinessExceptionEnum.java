package com.naiterui.ehp.bs.recommend.exception;

/**
 * 业务异常
 */
public enum BusinessExceptionEnum {

    /**
     * 业务异常
     */
    GROUP_NAME_ALREADY_EXISTS(13050412, "分组名称已存在"),
    PRESCRIPTION_NAME_ALREADY_EXISTS(13050413, "常用方名称已存在"),
    NOT_CHINESE_DOCTOR(13050414, "您暂无该处方权限"),
    NO_CHINESE_MEDICINE_RECORD(13050415, "没有中医病历"),
    MEDICINE_PRICE_NOT_CORRECT(13050416, "药品价格不正确"),
    MEDICINE_SUMMATION_NOT_CORRECT(13050417, "药品小计不正确"),
    MEDICINE_IS_OFF(13050418, "中药材已下架"),
    DOCTOR_IS_PRESCRIPTION_BLACK_LIST(13050419, "您尚未取得处方开具权限"),
    CASE_PARAM_OFFLINE_PERMISSION_UPDATE(13050420, "暂无编辑权限!"),
    CASE_PARAM_OFFLINE_PERMISSION_SEE(13050421, "暂无查看权限!"),
    NONE_USER_INFORMATION(13050422, "无用户信息!"),
    NONE_PATIENT_INFORMATION(13050423, "无患者信息!"),
    NONE_PARAMETER(13050424, "参数为空!"),
    NONE_OFFLINE_PRESCRIPTION(13050425, "该处方已被删除"),
    RESERVE_DATE_EXCEPTION(13050427, "复诊日期必须大于等于今天"),
    CHAR_LENGTH_EXCEED(13050426, "字段长度超出限制"),
    PRESCRIPTION_PRICE_CHANGE(13050428, "处方价格有更新，请重新确认"),
    NONE_TREATMENT_PLAN_PERMISSION(13050429, "未找到治疗方案"),
    MEDICATION_ADVICE_HAS_BEEN_CANCELED(13050430, "用药建议已作废"),
    MEDICATION_ADVICE_HAS_BEEN_CLAIMED(13050431, "来晚一步\n用药建议已被认领"),
    MEDICATION_ADVICE_HAS_NOT_BEEN_APPROVED(13050432, "用药建议尚未审核通过\n请稍后再试"),
    MEDICATION_ADVICE_HAS_BEEN_EFFECTIVENESS(13050433, "用药建议已失效"),
    ;

    private int code;
    private String value;

    BusinessExceptionEnum(int code, String value) {
        this.code = code;
        this.value = value;
    }

    public int getCode() {
        return code;
    }

    public String getValue() {
        return value;
    }
}
