package com.drstrong.health.common.dto.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCustomerInfoDTO {

    @ApiModelProperty(value = "客户Id")
    private Long customerId;

    @ApiModelProperty(value = "客户sn")
    private String customerSn;

    @ApiModelProperty(value = "任职")
    private String holdPosition;

    @ApiModelProperty(value = "门诊量")
    private String outpatientVolume;

    @ApiModelProperty(value = "病原结构")
    private String pathogenicStructure;

    @ApiModelProperty(value = "潜力")
    private String potential;

    @ApiModelProperty(value = "希望合作产品")
    private String collaborationProducts;

    @ApiModelProperty(value = "毕业院校")
    private String graduatedFrom;
}
