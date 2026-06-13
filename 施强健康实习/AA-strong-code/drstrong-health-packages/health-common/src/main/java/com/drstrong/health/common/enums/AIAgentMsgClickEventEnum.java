package com.drstrong.health.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum AIAgentMsgClickEventEnum {

    CONVERT_ARTIFICIAL(1, "convertArtificial", "转人工"),
    BUY_NOW(2, "buyNow", "立即购买"),
    SUPPLEMENTARY_MEDICAL_RECORDS(3,"supplementaryMedicalRecords","补充诊疗记录"),
    CHANGE_FOLLOWUP_VISIT(4,"changeFollowupVisit","修改日期"),
    CHANGE_FOLLOWUP_OK(5,"changeFollowupOk","确认日期"),
    APPOINTMENT_REGISTRATION(6,"appointmentRegistration","去预约挂号"),
    INQUIRE_DOCTOR(7,"inquireDoctor","咨询医生"),
    SUPPLEMENTARY_FOLLOWUP_DATE(8,"supplementaryFollowupDate","填写下次复诊日期"),
    GO_UNITE_DETAILS(9,"goUniteDetails","去续方"),
    GO_CONSULTATION(10,"goConsultation","去咨询"),
    CHANGE_ADDRESS(11,"changeAddress","修改收货地址"),
    VIEW_ORDER(12,"viewOrder","查看订单"),
    INVOICE(13,"invoice","开具发票"),
    TRACK_SHIPMENT(14,"trackShipment","查看物流"),
    RE_INVOICE(15,"reInvoice","重新开发票"),
    FOLLOW_OFFICIAL_ACCOUNT(16,"followOfficialAccount","关注公众号"),
    TREATMENT_PLAN(17,"treatmentPlan","治疗方案"),
    FILL_MEDICATION(18,"fillMedication","填写意向用药")

    ;

    private final Integer type;
    private final String value;
    private final String eventName;

}
