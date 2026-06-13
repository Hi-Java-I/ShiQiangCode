package com.drstrong.health.assistant.dto;


import lombok.Data;

@Data
public class DaWorkOrderDataRecordDTO {
    /**
     * 主键id
     */
    private Long id;
    /**
     * 工单类型
     * {@link cn.strong.letao.work.order.constants.WorkOrderBusinessType}
     */
    private Integer workOrderBusinessType;
    /**
     * 工单事件名称
     */
    private String workOrderEventName;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
    /**
     * 业务唯一事件标识的id，可以组合，以“-”分割
     */
    private String businessId;

    /**
     * 1:表示用药周期表(patient_medication_schedule)主键id；
     */
    private Integer businessType;

}
