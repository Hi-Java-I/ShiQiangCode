package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author zzw
 * @Date 2022/9/27
 * 工单业务类型
 **/
@Getter
@AllArgsConstructor
public enum WorkOrderBusinessTypeEnum {

    WATI_REPLY_PATIENT(1, "患者私聊"),
    WATI_PERFECT_PHARMACY(2, "建档（旧）"),
    FOLLOW_UP_TO_BE_CONFIRM(3, "[诊后]随访待确认（旧）"),
    EFFECT_OF_TRACKING(4, "[诊后]疗效跟踪（旧）"),
    TO_BE_PAY(5, "处方待购"),
    REMINDER(6, "[诊后]复诊提醒（旧）"),
    ORDER_REGISTER(7, "[诊前]预约待联系（旧）"),
    WAIT_RECEIVE(8, "问诊待接诊"),
    REFUND(9, "[诊后]退款待确认（旧）"),
    GUIDE_CONSULT(10, "导诊咨询"),
    FOLLOWING_PUSH(11, "疗效跟踪(待推送)（旧）"),
    FOLLOWING_FOLLOW(12, "疗效跟踪(待跟进)（旧）"),
    RENEWAL_APPLICATION(13, "续方"),
    SIGN(14, "签收"),

    // 2024-07-03 开通预约 改为 录入门诊时间
    OPEN_RESERVATION(15, "录入门诊时间"),
    TOMORROW_CLINIC(16, "明日就诊（旧）"),
    RESERVE_MEDICAL_RECORD(17, "诊后上传病历（旧）"),
    RESERVE_NOT_COMPLETED(18, "预约未就诊（旧）"),
    EFFECTIVENESS(19, "疗效判定（旧）"),
    PENDING_WHOLE_PATIENT_SERVICE_CREATE_EVENT(21, "待加入全病程服务（旧）"),
    FOLLOWUP_TRACK(22, "复诊跟踪"),
    TO_ADD_FOLLOWUP_DATE(23, "待添加复诊日期"),
    FOLLOWUP_DATE_DISAGREE(24, "复诊日期-不同意"),
    FOLLOWUP_DATE_UN_CONFIRM(25, "复诊日期-未确认"),

    // 2024-07-03 补充诊疗记录 改为 填写诊断及复诊日期
    SUPPLEMENT_MEDICAL_RECORD(26, "填写诊断及复诊日期"),
    // 有效扫码 改为 复诊核销
    EFFECTIVE_SCAN_CODE(27, "复诊核销"),
    DOCTOR_PRIVATE_CHAT(28, "医生私聊"),

    // 2024-07-03 BD协助 改为 发起健管工单
    BD_ASSISTANT(29, "发起健管工单"),
    EFFECTIVENESS_EVAL(30, "疗效判定"),
    PRESCRIPTION_RECOM_DENIED(31, "推荐处方审核未通过"),
    EFFECTIVENESS_TRACK(32, "疗效跟踪"),
    CUSTOM(20, "自定义工单"),

    FOLLOWUP_REMINDER(33, "复诊提醒"),
    DOCTOR_REGISTER(34, "医生注册成功"),
    AGREEMENT_APPROVAL(36, "协定方待审核"),
    AGREEMENT_DOCTOR_FAIL(37, "协定方医生审核不通过"),
    FOLLOWING_FEEDBACK(38, "疗效反馈"),
    REQUIREMENT_TRACKING(39, "需求跟踪"),
    HOSPITAL_FOLLOW_UP(40, "随访任务"),
    PRESCRIPTION_WAIT_PURCHASE_NUM(41, "处方待购数提醒"),
    PHONE_CONSULT_WAIT_RECEIVE(42, "电话咨询待接诊"),
    ;

    private Integer code;
    private String name;

    public static String getNameByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getCode(), code)).findFirst()
                .map(WorkOrderBusinessTypeEnum::getName).orElse("未知类型工单");
    }
}
