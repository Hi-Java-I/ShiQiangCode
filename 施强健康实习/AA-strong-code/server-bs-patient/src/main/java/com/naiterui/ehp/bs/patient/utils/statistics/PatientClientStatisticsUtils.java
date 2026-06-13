package com.naiterui.ehp.bs.patient.utils.statistics;

import com.drstrong.health.common.enums.MsgTypeEnum;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class PatientClientStatisticsUtils {

    public static boolean is100Scene(Integer msgType) {
        return Objects.equals(msgType, MsgTypeEnum.COMMON.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.ILLNESS_CONSULTING.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.REMAIN_RECOMMEND_FAILED.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.PATIENT_START_CONSULT_1H_NOT_PAY.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.PATIENT_START_CONSULT_TIMEOUT_NOT_PAY.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_TIMEOUT.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_REJECT_CONSULT.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_TIMEOUT.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_REJECT_FREE_CONSULT.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_ACCEPT_CONSULT.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_ACCEPT_CONSULT_BUT_NOT_REPLY.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.DOCTOR_ACCEPT_FREE_CONSULT_BUT_NOT_REPLY.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.CONSULT_END.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.RE_CONSULT_REMIND_TO_PATIENT.getBusinessType());
    }

    public static boolean is200Scene(Integer msgType) {
        return Objects.equals(msgType, MsgTypeEnum.CHINESE_RECOMMEND.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.WESTERN_RECOMMEND.getBusinessType())
                || Objects.equals(msgType, MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType());
    }
}
