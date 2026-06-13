package com.drstrong.health.common.vo.activityGroup;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ValidCaseSkuConfig {

    @ApiModelProperty(value = "项目ID")
    private Long projectId;

    @ApiModelProperty(value = "项目编码")
    private String projectCode;

    @ApiModelProperty(value = "药品SKU编码")
    private String skuCode;

    @ApiModelProperty(value = "默认用药周期天数")
    private BigDecimal defaultCycleDays;

    @ApiModelProperty(value = "项目机构分组ID")
    private Long activityProjectOrgGroupId;

    @ApiModelProperty(value = "分组名称")
    private String groupName;

}
