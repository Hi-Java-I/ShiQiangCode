package com.naiterui.ehp.bs.cms.modules.drugblacklist.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author zws
 */
@Data
@ApiModel("黑名单药品")
@Accessors(chain = true)
@NoArgsConstructor
@AllArgsConstructor
public class PatientDrugBlacklistItemVO {
    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("患者黑名单id")
    private Long patientDrugBlacklistId;

    @ApiModelProperty("商品id")
    private Long productId;

    @ApiModelProperty("产品编号")
    private String productNumber;

    @ApiModelProperty("商品名")
    private String productName;

    @ApiModelProperty("通用名")
    private String productCommonName;

    @ApiModelProperty("药品类型：1西药 2中药")
    private Integer drugType;
}