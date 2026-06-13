package com.naiterui.ehp.bs.recommend.bo;

import lombok.Data;

@Data
public class DrMedicationRecomInfoBO {
    /**
     * 处方笺
     */
    private String serialNumber;
    /**
     * 处方id
     */
    private Long recommendId;

    /**
     * 处方类型
     */
    private Integer recomType;
    /**
     * 诊断id
     */
    private Long diagnosisId;
    /**
     * 诊断名称
     */
    private String diagnosisName;
    /**
     * 诊断类型
     */
    private Integer diagnosisType;


}
