package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 用药周期计划请求参数
 */
@Data
@Accessors(chain = true)
public class MedicationCyclePlanReq {

    @ApiModelProperty("处方id 目前开方传该参数")
    private Long recommendId;

    @ApiModelProperty("处方笺编号：目前售后传该参数")
    private String serialNumber;

    @ApiModelProperty("是否是协定方类型 是的话需要补充查询协定方编号 不是以skuCode为维度 而是整体维度")
    private Integer agreementPrescriptionType;

    @ApiModelProperty("协定方编码")
    private String prescriptionSn;

    @ApiModelProperty("skuId")
    private Long skuId;

    @ApiModelProperty("skuCode")
    private String skuCode;

    @ApiModelProperty("skuName")
    private String skuName;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("退款数")
    private BigDecimal refundNum;

    @ApiModelProperty("原数量")
    private BigDecimal originNum;

    @ApiModelProperty("售后单编号")
    private String postSaleSn;

    @ApiModelProperty("退款金额")
    private BigDecimal returnPrice;

    @ApiModelProperty("订单金额")
    private BigDecimal payAmount;

    @ApiModelProperty("售后单编号")
    private Long changeBy;

}
