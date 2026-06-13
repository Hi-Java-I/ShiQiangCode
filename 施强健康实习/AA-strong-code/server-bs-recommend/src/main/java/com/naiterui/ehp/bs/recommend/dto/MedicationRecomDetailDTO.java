package com.naiterui.ehp.bs.recommend.dto;

import lombok.Data;

@Data
public class MedicationRecomDetailDTO {
    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 处方类型：1 西药处方 2 中药处方
     */
    private Integer recomType;

    /**
     * 药品skuId
     */
    private Long skuId;

    /**
     * 药品名称
     */
    private String name;

    /**
     * 药品规格
     */
    private String medicineCode;


    private String commonName;
}
