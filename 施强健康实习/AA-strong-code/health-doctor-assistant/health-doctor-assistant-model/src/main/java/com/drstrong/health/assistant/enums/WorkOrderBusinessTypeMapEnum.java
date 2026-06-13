package com.drstrong.health.assistant.enums;

import com.drstrong.health.common.enums.HealthArchivesOperateTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * @author zws
 * 工单类型日志映射
 */

@Getter
@AllArgsConstructor
public enum WorkOrderBusinessTypeMapEnum {
    HUIHUI_PRIVATE_CHAT(1, "私聊工单", HealthArchivesOperateTypeEnum.PRIVATE_CHAT_WORK_ORDER),
    BUILD_RECORD(2, "建档工单", HealthArchivesOperateTypeEnum.FILING_WORK_ORDER),
    FOLLOW_UP_CONFIRM(3, "随访确认工单", HealthArchivesOperateTypeEnum.INQUIRY_AFTER_FOLLOW_UP_TO_CONFIRM),
    FOLLOWING(4, "疗效跟踪工单", HealthArchivesOperateTypeEnum.INQUIRY_AFTER_EFFICACY_TRACK_TO_PUSH),
    TO_BE_PAY(5, "待支付工单", HealthArchivesOperateTypeEnum.PRESCRIPTION_WAITING_WORK_ORDER),
    REMINDER(6, "复诊提醒工单", HealthArchivesOperateTypeEnum.INQUIRY_AFTER_SUBSEQUENT_VISIT_REMIND),
    ORDER_REGISTER(7, "预约挂号工单", HealthArchivesOperateTypeEnum.INQUIRY_BEFORE_APPOINTMENT_TO_CONTACT),
    WAIT_RECEIVE(8, "待接诊工单", HealthArchivesOperateTypeEnum.INQUIRY_BEFORE_WAITING_TREAT_PAY),
    REFUND(9, "退款工单", HealthArchivesOperateTypeEnum.INQUIRY_AFTER_REFUND_CONFIRM),
    GUIDE_CONSULT(10, "导诊咨询工单", HealthArchivesOperateTypeEnum.INQUIRY_BEFORE_HOSPITAL_GUIDE),
    CUSTOM(20, "自定义工单", HealthArchivesOperateTypeEnum.DEFINITION);

    private final Integer code;
    private final String name;
    private final HealthArchivesOperateTypeEnum relation;


    public static WorkOrderBusinessTypeMapEnum getByCode(Integer code) {
        return Arrays.stream(values()).filter(x -> x.getCode().equals(code))
                .findFirst().orElse(null);
    }
}
