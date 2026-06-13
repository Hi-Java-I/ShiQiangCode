package com.naiterui.ehp.bs.recommend.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AddRecomDiagnosisBO {

    /**
     * 处方实例id
     */
    private Long recommendId;

    /**
     * 诊断id
     */
    private Long diagnosisId;

    /**
     * 诊断名称
     */
    private String name;

    /**
     * 诊断的补充说明
     */
    private String remark;

    /**
     * 诊断标识 0:标准库, 1:自定义
     */
    private Integer type;

    /**
     * 诊断类型 1：西医诊断 2：中医诊断
     */
    private Integer diagnosisType;


    /**
     * 处方实例类型 0：线上  1：线下
     */
    private Integer prescriptionType;
}
