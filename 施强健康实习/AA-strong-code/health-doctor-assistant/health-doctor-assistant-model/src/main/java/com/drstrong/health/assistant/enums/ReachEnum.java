package com.drstrong.health.assistant.enums;

import com.drstrong.health.eventtrace.enums.ImGroupTypeEnum;
import com.drstrong.health.eventtrace.enums.PhoneTypeEnum;
import com.drstrong.health.eventtrace.enums.SmsTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/8/28 18:39
 */
@Getter
@AllArgsConstructor
public enum ReachEnum {

    IM_PATIENT_DOCTOR_GRO0UP(1, ImGroupTypeEnum.PATIENT_DOCTOR_GROUP.getTypeName(), "三方会话"),
    IM_DOCTOR_GROUP(2, ImGroupTypeEnum.DOCTOR_GROUP.getTypeName(), "医生私聊"),
    IM_PATIENT_GROUP(3, ImGroupTypeEnum.PATIENT_GROUP.getTypeName(), "患者私聊"),
    PHONE_CALL_TO_DOCTOR_RECORD(4, PhoneTypeEnum.CALL_TO_DOCTOR_RECORD.getPhoneType(), "医生虚拟电话"),
    PHONE_CALL_TO_PATIENT_RECORD(5, PhoneTypeEnum.CALL_TO_PATIENT_RECORD.getPhoneType(), "患者虚拟电话"),
    PHONE_PATIENT_GROUP(6, PhoneTypeEnum.CALL_TO_BD_RECORD.getPhoneType(), "BD虚拟电话"),
//    IM_PATIENT_GUIDE_GROUP(7, ImGroupTypeEnum.PATIENT_GUIDE_GROUP.getTypeName(), "患者导诊私聊"),
    NO_TRACE(8, "noTrace", "无痕迹"),
    SEND_TO_DOCTOR_RECORD(9, SmsTypeEnum.SEND_TO_DOCTOR_RECORD.getSmsType(),"医生短信"),
    SEND_TO_PATIENT_RECORD(10, SmsTypeEnum.SEND_TO_PATIENT_RECORD.getSmsType(),"患者短信"),
    ;

    private final Integer code;
    private final String eventType;
    private final String name;

    public static ReachEnum getCodeByEventType(String eventType) {
        return Arrays.stream(values()).filter(x -> Objects.equals(x.getEventType(), eventType)).findFirst().orElse(null);
    }

}
