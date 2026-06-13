package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("用户电子签名")
public class EsignDTO {

    @ApiModelProperty("用户中心id")
    private Long ucUserId;

    @ApiModelProperty("电子签名类型 0 合同签章")
    private Integer esignType;

    @ApiModelProperty("签章图片路径")
    private String esignUrl;

}
