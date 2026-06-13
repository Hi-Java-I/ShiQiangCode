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
@ApiModel("辅助号绑定信息")
public class HelperBindInfoDTO {

    @ApiModelProperty("辅助号id")
    private Long id;

    @ApiModelProperty("辅助号id")
    private String phone;

    @ApiModelProperty("辅助号姓名")
    private String realName;

    @ApiModelProperty("辅助号用户中心id")
    private Long helperUcId;

    @ApiModelProperty("账户状态0:正常，1:禁用")
    private Integer accountStatus;

    @ApiModelProperty("医生用户中心id")
    private Long doctorUcId;

    @ApiModelProperty("是否绑定0否，1是")
    private Integer bindStatus;
}
