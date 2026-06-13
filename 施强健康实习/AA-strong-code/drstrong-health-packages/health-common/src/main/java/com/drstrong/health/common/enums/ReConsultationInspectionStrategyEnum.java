package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @Author Zan
 * @Create 2024/11/15 9:23
 * @ClassName: ReConsultationInspectionStrategyEnum
 * @Description : 复诊提醒工单痕迹/触达策略枚举
 */
@AllArgsConstructor
@Getter
public enum  ReConsultationInspectionStrategyEnum {

    DOCTOR_IM_REACH(1, "ReConsultationDoctorImMsgReachStrategy", "reConsultationDoctorImMsgReachStrategy"),
    DOCTOR_IM_TRACE(2, "ReConsultationDoctorImMsgTraceStrategy", "reConsultationDoctorImMsgTraceStrategy"),
    DOCTOR_PHONE_REACH(3, "ReConsultationDoctorPhoneReachStrategy", "reConsultationDoctorPhoneReachStrategy"),
    DOCTOR_PHONE_TRACE(4, "ReConsultationDoctorPhoneTraceStrategy", "reConsultationDoctorPhoneTraceStrategy"),
    DOCTOR_SMS_REACH(5, "ReConsultationDoctorSmsReachStrategy", "reConsultationDoctorSmsReachStrategy"),
    DOCTOR_SMS_TRACE(6, "ReConsultationDoctorSmsTraceStrategy", "reConsultationDoctorSmsTraceStrategy"),
    PATIENT_IM_REACH(7, "ReConsultationPatientImMsgReachStrategy", "reConsultationPatientImMsgReachStrategy"),
    PATIENT_IM_TRACE(8, "ReConsultationPatientImMsgTraceStrategy", "reConsultationPatientImMsgTraceStrategy"),
    PATIENT_PHONE_REACH(9, "ReConsultationPatientPhoneReachStrategy", "reConsultationPatientPhoneReachStrategy"),
    PATIENT_PHONE_TRACE(10, "ReConsultationPatientPhoneTraceStrategy", "reConsultationPatientPhoneTraceStrategy"),
    PATIENT_SMS_REACH(11, "ReConsultationPatientSmsReachStrategy", "reConsultationPatientSmsReachStrategy"),
    PATIENT_SMS_TRACE(12, "ReConsultationPatientSmsTraceStrategy", "reConsultationPatientSmsTraceStrategy"),
    NEED_MEDICINE_RECORD(13, "ReConsultationNeedMedicineRecordStrategy", "reConsultationNeedMedicineRecordStrategy"),
    BD_IM_REACH(14, "ReConsultationBdImMsgReachStrategy", "reConsultationBdImMsgReachStrategy"),
    BD_PHONE_REACH(15, "ReConsultationBdPhoneReachStrategy", "reConsultationBdPhoneReachStrategy"),
    BD_SMS_REACH(16, "ReConsultationBdSmsReachStrategy", "reConsultationBdSmsReachStrategy");

    private Integer value;

    private String strategyClassName;

    private String strategySqlName;

    // 根据strategyClassName查找对应的strategySqlName，并在找不到时抛出异常
    public static String getSqlNameByClassName(String strategyClassName) {
        return Arrays.stream(values())
                .filter(strategy -> Objects.equals(strategy.getStrategyClassName(), strategyClassName))
                .findFirst()
                .map(ReConsultationInspectionStrategyEnum::getStrategySqlName)
                .orElseThrow(() -> new NoSuchElementException("没有找到对应的strategySqlName"));
    }

    // 根据strategyClassName获取对应的IM/Phone/Sms类型
    public static QualityInspectionRuleEnum getQualityRuleByStrategy(String strategy) {
        if (strategy.contains("Im")) {
            return QualityInspectionRuleEnum.IM;
        } else if (strategy.contains("Phone")) {
            return QualityInspectionRuleEnum.PHONE;
        } else if (strategy.contains("Sms")) {
            return QualityInspectionRuleEnum.SMS;
        } else if (strategy.contains("MedicineRecord")) {
            return QualityInspectionRuleEnum.MEDICINE_RECORD;
        } else {
            return QualityInspectionRuleEnum.OTHER;
        }
    }

}
