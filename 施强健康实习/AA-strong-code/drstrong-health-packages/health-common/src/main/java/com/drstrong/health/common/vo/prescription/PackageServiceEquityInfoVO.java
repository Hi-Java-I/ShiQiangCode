package com.drstrong.health.common.vo.prescription;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
@ApiModel(value = "服务包权益明细")
public class PackageServiceEquityInfoVO {

    @ApiModelProperty("权益ID")
    private Long id;

    @ApiModelProperty("权益名称")
    private String name;

    @ApiModelProperty("权益类型")
    private Integer equityType;

    @ApiModelProperty("权益值")
    private Integer equityTypeValue;

    @ApiModelProperty("排序")
    private Integer sortNumber;

    @ApiModelProperty("权益说明")
    private String instructions;

}
