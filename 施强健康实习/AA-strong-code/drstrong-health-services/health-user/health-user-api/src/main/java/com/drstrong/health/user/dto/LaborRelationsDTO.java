package com.drstrong.health.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@ApiModel("劳动关系")
public class LaborRelationsDTO {

    @ApiModelProperty("用户中心id")
    private Long ucUserId;

    @ApiModelProperty("0 灵工 1 劳务")
    private Integer laborStatus;
}
