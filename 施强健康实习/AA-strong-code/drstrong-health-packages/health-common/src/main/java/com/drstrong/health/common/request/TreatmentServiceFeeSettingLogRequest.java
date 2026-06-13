package com.drstrong.health.common.request;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TreatmentServiceFeeSettingLogRequest {

    @ApiModelProperty("主键id")
    private Long id;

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

    @ApiModelProperty("处方业务类型，1：西医处方 2：中医处方 3：健康辅助方")
    private Integer recomType;

    @ApiModelProperty("方笺流水编号")
    private String recommendSn;

    @ApiModelProperty("sku编码")
    private String skuCode;
    @ApiModelProperty("sku_id")
    private Long skuId;
    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("主键id List")
    private List<Long> idList;
    @ApiModelProperty("患者用户中心IDList")
    private List<Long> ucPatientIdList;
    @ApiModelProperty("医生用户中心ID List")
    private List<Long> ucDoctorIdList;
    @ApiModelProperty("方笺流水编号 List")
    private List<String> recommendSnList;
    @ApiModelProperty("问诊id List")
    private List<Long> consultIdList;
    @ApiModelProperty("处方id List")
    private List<Long> recommendIdList;
    @ApiModelProperty("sku编码 List")
    private List<String> skuCodeList;
}