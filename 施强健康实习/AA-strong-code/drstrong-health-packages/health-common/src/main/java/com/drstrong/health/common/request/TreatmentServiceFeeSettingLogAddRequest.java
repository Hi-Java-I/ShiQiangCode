package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class TreatmentServiceFeeSettingLogAddRequest {

    @ApiModelProperty("设置值(价格)")
    private Long settingValue;

    @ApiModelProperty("(价格) (分)")
    private Long payAmount;

    @ApiModelProperty("(价格) (元)")
    private BigDecimal payAmountYuan;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    //@NotNull(message = "ucPatientId not null")
    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    //@NotNull(message = "consultId not null")
    @ApiModelProperty("问诊id")
    private Long consultId;

    @NotNull(message = "recommendId not null")
    @ApiModelProperty("处方id")
    private Long recommendId;

    @NotNull(message = "recommendSn not null")
    @ApiModelProperty("方笺流水编号")
    private String recommendSn;

    @NotNull(message = "parentSn not null")
    @ApiModelProperty("联合处方编号")
    private String parentSn;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku_id")
    private Long skuId;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("处方类型：1 西药处方 2 中药处方 3健康辅助方 --中药需求添加字段")
    private Integer recomType;

}