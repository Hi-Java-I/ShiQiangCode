package com.drstrong.health.common.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TreatmentServiceFeeSettingLogResponse {

    public final static Integer FEE_STATUS_NO_SET = 0;
    public final static Integer FEE_STATUS_HAD_PAY = 1;
    public final static Integer FEE_STATUS_HAD_SET = 2;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("0:未设置 1:患者已经支付 2：您已经设置值")
    private Integer feeStatus;

    @ApiModelProperty("设置值(价格)")
    private Long settingValue;

    @ApiModelProperty("(价格) (分)")
    private Long payAmount;

    @ApiModelProperty("(价格) (元)")
    private BigDecimal payAmountYuan;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("处方id")
    private Long recommendId;

    @ApiModelProperty("方笺流水编号")
    private String recommendSn;

    @ApiModelProperty("联合处方编号")
    private String parentSn;

    @ApiModelProperty("处方业务类型，1：西医处方 2：中医处方 3：健康辅助方")
    private Integer recomType;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku_id")
    private Long skuId;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("患者已支付文案")
    private String patientPayText;
}
