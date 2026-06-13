package com.drstrong.health.common.enums;

import com.alibaba.fastjson.annotation.JSONType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @Author zkp
 * @Date 2022/6/10 19:48
 * 健康档案操作类型枚举
 **/
@Getter
@JSONType(serializeEnumAsJavaBean = true)
@JsonFormat(shape = JsonFormat.Shape.OBJECT)
@AllArgsConstructor
public enum HealthArchivesOperateTypeEnum {

    /**
     * 健康信息
     */
    HEALTH_INFO(1, "健康信息"),
    /**
     * 线上病历
     */
    ONLINE_CASE(2, "线上病历"),
    /**
     * 线下病历
     */
    OFFLINE_CASE(3, "线下病历"),
    /**
     * 西药处方
     */
    WEST_PRESCRIPTION(4, "线上处方-西药处方"),
    /**
     * 中药处方
     */
    CHINESE_PRESCRIPTION(5, "线上处方-中药处方"),
    /**
     * 健康辅助方
     */
    HEALTH_PRESCRIPTION(6, "健康辅助方"),
    /**
     * 随访量表
     */
    SURVEY(7, "随访量表"),
    /**
     * 检查表单
     */
    CHECKLIST(8, "检查表单"),
    /**
     * 沟通小结
     */
    COMMUNICATION_SUMMARY(9, "沟通小结"),
    /**
     * 在线问诊
     */
    ONLINE_INQUIRY(10, "在线问诊"),
    /**
     * 预约挂号
     */
    APPOINTMENT_REGISTER(11, "复诊预约"),
    /**
     * 通话记录
     */
    CALL_RECORD(12, "通话记录"),
    /**
     * 私聊工单
     */
    PRIVATE_CHAT_WORK_ORDER(13, "私聊工单"),
    /**
     * 建档工单
     */
    FILING_WORK_ORDER(14, "建档工单"),
    /**
     * 处方待购工单
     */
    PRESCRIPTION_WAITING_WORK_ORDER(15, "处方待购工单"),
    /**
     * [诊前]预约待联系
     */
    INQUIRY_BEFORE_APPOINTMENT_TO_CONTACT(16, "[诊前]预约待联系"),
    /**
     * [诊前]医生待接诊
     */
    INQUIRY_BEFORE_WAITING_TREAT_PAY(17, "[诊前]医生待接诊"),
    /**
     * [诊前]导诊咨询
     */
    INQUIRY_BEFORE_HOSPITAL_GUIDE(19, "[诊前]导诊咨询"),
    /**
     * [诊中]患者待支付
     */
    INQUIRY_IN_PATIENT_TO_PAY(20, "[诊中]患者待支付"),
    /**
     * [诊后]随访待确认
     */
    INQUIRY_AFTER_FOLLOW_UP_TO_CONFIRM(21, "[诊后]随访待确认"),
    /**
     * [诊后]待完善档案
     */
    INQUIRY_AFTER_RECORD_TO_PERFECT(22, "[诊后]待完善档案"),
    /**
     * [诊后]疗效跟踪
     */
    INQUIRY_AFTER_EFFICACY_TRACK_TO_PUSH(23, "[诊后]疗效跟踪"),
    /**
     * [诊后]复诊提醒
     */
    INQUIRY_AFTER_SUBSEQUENT_VISIT_REMIND(25, "[诊后]复诊提醒"),
    /**
     * [诊后]退款待确认
     */
    INQUIRY_AFTER_REFUND_CONFIRM(26, "[诊后]退款待确认"),
    /**
     * [诊后]检查单录入
     */
    INQUIRY_AFTER_CHECKLIST_ENTERING(27, "[诊后]检查单录入"),
    /**
     * [其他]待回复患者
     */
    OTHER_REPLY_PATIENT(28, "[其他]待回复患者"),

    /**
     * 自定义工单
     */
    DEFINITION(29, "自定义工单"),

    UNION_PRESCRIPTION_INSTANCE(30, "线上处方-联合");

    private final Integer logType;
    private final String operation;

    public static HealthArchivesOperateTypeEnum getByValue(Integer value) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getLogType(), value)).findFirst().orElse(null);
    }

    public static HealthArchivesOperateTypeEnum getByDes(String des) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getOperation(), des)).findFirst().orElse(null);
    }

    public static List<HealthArchivesOperateTypeEnum> getDefaultHealthArchivesOperateTypeEnumList() {
        HealthArchivesOperateTypeEnum[] healthArchivesOperateTypeEnums = {HEALTH_INFO, ONLINE_CASE, OFFLINE_CASE,
                WEST_PRESCRIPTION, CHINESE_PRESCRIPTION, HEALTH_PRESCRIPTION,
                SURVEY, CHECKLIST, COMMUNICATION_SUMMARY, UNION_PRESCRIPTION_INSTANCE};
        return Arrays.asList(healthArchivesOperateTypeEnums);
    }
}
