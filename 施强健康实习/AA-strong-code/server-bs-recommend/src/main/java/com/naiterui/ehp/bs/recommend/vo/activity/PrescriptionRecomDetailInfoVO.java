package com.naiterui.ehp.bs.recommend.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author zws
 * 活动推荐处方
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class PrescriptionRecomDetailInfoVO implements Serializable {

    private Long id;

    @ApiModelProperty("处方推荐ID")
    private Long prescriptionRecomId;

    @ApiModelProperty("药品Id")
    private Long medicineId;

    @ApiModelProperty("机构ID")
    private Long agencyId;

    @ApiModelProperty("spuId")
    private Long spuId;

    @ApiModelProperty("药品CODE")
    private String medicineCode;

    @ApiModelProperty("药品名称")
    private String medicineName;

    @ApiModelProperty("药品数量")
    private Integer medicineNum;

    @ApiModelProperty("用药周期")
    private Double medicineCycle;

    @ApiModelProperty("用药周期单位")
    private String medicineCycleUnit;
}
