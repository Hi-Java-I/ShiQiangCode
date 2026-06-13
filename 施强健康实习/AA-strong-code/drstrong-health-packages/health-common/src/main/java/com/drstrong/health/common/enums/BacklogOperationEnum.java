package com.drstrong.health.common.enums;

/**
 * 预约操作类型枚举
 *
 * @author xushaohua
 * @date 2022-07-04
 */
public enum BacklogOperationEnum {

    /**
     * 线下预约挂号相关
     */
    RESERVE_SUCCESS(0, "线下挂号预约成功"),
    RESERVE_CONFIRM(1, "线下挂号确认预约"),
    RESERVE_CANCEL(2, "线下挂号取消预约单"),
    RESERVE_NOT_CONSULT(3, "线下挂号确认未就诊"),
    RESERVE_CONSULT(4, "线下挂号确认已就诊"),
    RESERVE_NOT_PRESCRIBE(5, "线下挂号无需开方"),
    RESERVE_PRESCRIBE(6, "线下挂号开具处方"),
    RESERVE_MODIFY(7, "线下挂号修改时间成功"),

    /**
     * 问诊相关
     */
    DOCTOR_ACCEPT_CONSULT_GENERATE(10, "生成医生待接诊待办"),
    DOCTOR_ACCEPT_CONSULT_CLOSE(11, "关闭医生待接诊待办"),
    DOCTOR_ACCEPT_CONSULT_EXPIRE(12, "医生待接诊待办失效"),
    PATIENT_APPLY_XUFANG_GENERATE(20, "生成患者申请续方待办"),
    PATIENT_APPLY_XUFANG_CLOSE(21, "关闭患者申请续方待办"),
    PATIENT_APPLY_XUFANG_EXPIRE(22, "患者申请续方待办失效"),
    DOCTOR_TEAM_CONSULT_GENERATE(23, "生成医生团队医生代接诊代办"),
    DOCTOR_TEAM_CONSULT_CLOSE(24, "处理医生团队医生代接诊代办"),

    /**
     * 财务临税登记相关
     */
    DOCTOR_BIND_BANK_CARD_GENERATE(30, "生成医生绑定银行卡待办"),
    DOCTOR_BIND_BANK_CARD_CLOSE(31, "关闭医生绑定银行卡待办"),
    DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT_GENERATE(40, "生成医生确认结算协议待办"),
    DOCTOR_CONFIRM_SETTLEMENT_AGREEMENT_CLOSE(41, "关闭医生确认结算协议待办"),
    DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_GENERATE(50, "生成医生确认亲属卡协议待办"),
    DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_CLOSE(51, "关闭医生确认亲属卡协议待办"),
    DOCTOR_CONFIRM_RELATIVITY_CARD_AGREEMENT_REPEAL(52, "作废医生确认亲属卡协议待办"),

    DOCTOR_TOMORROW_CURE_GENERATE(60, "生成医生明日复诊待办"),
    DOCTOR_TOMORROW_CURE_CLOSE(61, "关闭医生明日复诊待办"),

    PRESCRIPTION_AUDIT_GENERATE(62, "生成协定方待审核待办"),
    PRESCRIPTION_AUDIT_CLOSE(63, "关闭协定方待审核待办"),
    PRESCRIPTION_AUDIT_INVALID(64, "失效协定方待审核待办"),

    /**
     * 预病历
     */
    PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE(65, "生成预病历待办"),
    PRE_PRESCRIPTION_WAIT_AUDIT_CLOSE(66, "取消预病历待办"),
    PRE_PRESCRIPTION_WAIT_AUDIT_INVALID(67, "失效预病历待办"),
    PRE_PRESCRIPTION_WAIT_AUDIT_GENERATE_AS_DONE(68, "生成已完成状态的预病历待办"),


    DOCTOR_FACIAL_RECOGNITION_GENERATE(70, "生成医生人脸识别待办"),
    DOCTOR_FACIAL_RECOGNITION_CLOSE(71, "关闭医生人脸识别待办"),
    DOCTOR_TAX_UPDATE_GENERATE(73, "生成税务相关合同更新待办"),
    DOCTOR_TAX_UPDATE_CLOSE(74, "关闭税务相关合同更新待办"),

    UNDER_CONSULTATION_WAIT_FOR_REPLY_CREATE(75, "生成问诊中待回复待办"),
    UNDER_CONSULTATION_WAIT_FOR_REPLY_COMPLETE(76, "完成问诊中待回复待办"),
    UNDER_CONSULTATION_WAIT_FOR_REPLY_EXPIRE(77, "失效问诊中待回复待办"),



    /**
     * 乐桃学院-心身课堂回调待办
     */
    LE_TAO_ACADEMY_GENERATE(80, "生成乐桃学院-心身课堂待办"),
    LE_TAO_ACADEMY_CLOSE(81, "关闭乐桃学院-心身课堂待办"),
    LE_TAO_ACADEMY_INVALID(82, "失效乐桃学院-心身课堂待办"),

    DOCTOR_SHARE_CASES_GENERATE(83, "生成医生分享案例代办"),
    DOCTOR_SHARE_CASES_CLOSE(84, "关闭医生分享案例代办"),
    DOCTOR_SHARE_CASES_INVALID(85, "失效医生分享案例代办"),

    /**
     * 三方回调待办
     */
    THIRD_PARTY_HEALTH_TASK_GENERATE(101, "三方回调生成待办"),
    THIRD_PARTY_HEALTH_TASK_CLOSE(102, "三方回调完成待办"),
    THIRD_PARTY_HEALTH_TASK_INVALID(103, "三方回调失效待办"),

    /**
     * 电话咨询待办
     */
    PHONE_CONSULTATION_WAIT_AUDIT_GENERATE(111, "生成电话咨询待办"),
    PHONE_CONSULTATION_WAIT_AUDIT_COMPLETE(112, "完成电话咨询待办"),
    PHONE_CONSULTATION_WAIT_AUDIT_INVALID(113, "失效电话咨询待办"),

    /**
     * 视频咨询待办
     */
    VIDEO_CONSULTATION_WAIT_AUDIT_GENERATE(121, "生成视频咨询待办"),
    VIDEO_CONSULTATION_WAIT_AUDIT_COMPLETE(122, "完成视频咨询待办"),
    VIDEO_CONSULTATION_WAIT_AUDIT_INVALID(123, "失效视频咨询待办"),
    ;


    private int value;
    private String desc;

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    BacklogOperationEnum() {
    }

    BacklogOperationEnum(int value, String desc) {
        this.value = value;
        this.desc = desc;
    }

    public static BacklogOperationEnum getReserveOperationEnum(int value) {
        for (BacklogOperationEnum reserveOperation : BacklogOperationEnum.values()) {
            if (value == reserveOperation.getValue()) {
                return reserveOperation;
            }
        }
        return null;
    }
}
