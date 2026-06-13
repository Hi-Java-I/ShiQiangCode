package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author huangpeng
 * @description TreatmentPlanFeeInfo
 * @since 2025/1/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("治疗方案费用信息")
public class TreatmentPlanFeeInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("联合处方编码")
    private String instanceSn;

    @ApiModelProperty("新药费(元)")
    private BigDecimal medicineFee;

    @ApiModelProperty("诊后病程服务费(元)")
    private BigDecimal postServiceFee;

    @ApiModelProperty("医生ID")
    private Long doctorId;
}
