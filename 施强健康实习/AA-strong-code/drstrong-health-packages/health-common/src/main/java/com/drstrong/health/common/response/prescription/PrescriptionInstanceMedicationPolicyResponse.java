package com.drstrong.health.common.response.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author liuqiuyi
 * @date 2024/10/12 11:32
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("处方实例政策信息 响应值")
public class PrescriptionInstanceMedicationPolicyResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方实例类型 1:西医处方 2:中医处方 3:健康辅助方")
    private Integer instanceType;

    @ApiModelProperty("处方实例id(处方实例表(dr_medication_recom)id)")
    private Long instanceId;

    @ApiModelProperty("处方实例编号(处方实例表(dr_medication_recom)serial_number)")
    private String instanceSn;

    @ApiModelProperty("detail表关联skuId(存在新旧skuId)")
    private Long skuId;

    @ApiModelProperty("sku编码 商品-P开头,药品-M开头,中药-Z开头,协定方-X开头,健康用品-H开头")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("sku数量")
    private Integer skuNum;

    @ApiModelProperty("份额(套餐存在小数情况)")
    private BigDecimal quantity;

    @ApiModelProperty("关联业务类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品")
    private Integer businessType;

    @ApiModelProperty("关联业务code(协定方code、推荐处方code、套餐code、skuCode)")
    private String businessCode;

    @ApiModelProperty("政策ID")
    private Long policyId;
}
