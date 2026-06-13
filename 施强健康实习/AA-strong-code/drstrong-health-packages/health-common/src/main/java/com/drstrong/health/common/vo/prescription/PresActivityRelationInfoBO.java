package com.drstrong.health.common.vo.prescription;

import lombok.Data;

@Data
public class PresActivityRelationInfoBO {

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 处方类型(0:线上处方，1:线下处方)
     */
    private Integer prescriptionType;

    /**
     * 活动模板id
     */
    private Long activityTemplateId;

    /**
     * 是否临观(0:否，1:是)
     */
    private Integer activityFlag;

    /**
     * 医助是否修改活动标识(0:否，1:是)
     */
    private Integer daModifyFlag;

}
