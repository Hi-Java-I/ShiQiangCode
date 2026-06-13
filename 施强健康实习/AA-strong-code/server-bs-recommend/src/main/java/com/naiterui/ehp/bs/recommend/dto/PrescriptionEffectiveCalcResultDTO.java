package com.naiterui.ehp.bs.recommend.dto;

import lombok.Data;

@Data
public class PrescriptionEffectiveCalcResultDTO {

    /**
     * 判定类型：1-推荐方 2-协定方 3-药品/药材
     */
    private Integer medicineType;

    /**
     * 药品/药材code
     */
    private String medicineCode;

    /**
     * 诊断类型 1诊断 2中医证型
     */
    private Integer diagnosisType;

    /**
     * 诊断ID
     */
    private Long diagnosisId;

    /**
     * 有效率（有效记录数 / 总记录数）
     */
    private Double effectiveRate;

    /**
     * 治愈率（治愈记录数 / 总记录数）
     */
    private Double cureRate;
}
