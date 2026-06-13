package com.drstrong.health.common.dto.prescription;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "CommonskuDTO对象", description = "通用药品DTO实体")
public class PrescriptionSkuDTO implements Serializable {

    private static final long serialVersionUID = 2873453690914718036L;

    @ApiModelProperty("sku类型 1:西药 2:中药")
    private Integer skuType;

    @ApiModelProperty("sku编码")
    private String skuCode;

    @ApiModelProperty("sku名称")
    private String skuName;

    @ApiModelProperty("sku数量(西药数量,中药单位克)")
    private BigDecimal skuNum;

    @ApiModelProperty("处方编码")
    private String prescriptionSn;

    @ApiModelProperty("是否可见:0-不可见,1-可见")
    private Integer visibleFlag;

}
