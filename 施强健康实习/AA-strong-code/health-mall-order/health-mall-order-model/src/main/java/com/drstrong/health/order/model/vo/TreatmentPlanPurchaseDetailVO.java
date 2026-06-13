package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author huangpeng
 * @description OrderDrugDetailVO
 * @since 2023/12/15
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "治疗方案明细")
@Data
public class TreatmentPlanPurchaseDetailVO implements Serializable {

    private static final long serialVersionUID = 1965125238050057446L;

    @ApiModelProperty("父订单号")
    private String parentOrderSn;

    @ApiModelProperty("治疗方案编号")
    private String instanceSn;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者电话")
    private String patientPhone;

    @ApiModelProperty("收货人电话")
    private String receiverPhone;

    @ApiModelProperty("互联网医院id:1-海南 2-桐庐")
    private Long agencyId;

    @ApiModelProperty("店铺名称")
    private String storeName;

    @ApiModelProperty("实付合计(元)")
    @Builder.Default
    private BigDecimal payTotalAmount = BigDecimal.ZERO;

    @ApiModelProperty("药费(元)")
    @Builder.Default
    private BigDecimal medicineFee = BigDecimal.ZERO;

    @ApiModelProperty("诊后病程服务费(元)")
    @Builder.Default
    private BigDecimal postServiceFee = BigDecimal.ZERO;

    @ApiModelProperty("诊疗费(元)")
    @Builder.Default
    private BigDecimal treatmentServiceFee = BigDecimal.ZERO;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("创建时间")
    private LocalDateTime orderCreatedTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime orderPayTime;

    @ApiModelProperty("支付流水号")
    private String payTransactionId;
}
