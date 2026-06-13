package com.drstrong.health.common.mq;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 续方待申请工单生成MQ
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RequireMedicationWorkOrderMsg extends BaseMessage{
    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;


    /**
     * 患者用户中心id
     */
    private Long ucPatientId;


    /**
     * 医生id
     */
    private Long doctorId;


    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 续方申请
     */
    private Long medicationRequireId;

    private String serialNumber;

    /**
     * 处方父编号
     */
    private String parentInstanceSn;

    /**
     * 续方待办类型 1-续方库存不足 null或者0-续方待处理
     */
    private Integer backlogType;

    /**
     * 库存不足的sku名称
     */
    private List<String> skuNames;
}
