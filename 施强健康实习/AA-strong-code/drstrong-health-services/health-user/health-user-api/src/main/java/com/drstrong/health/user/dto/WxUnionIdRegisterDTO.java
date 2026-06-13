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
@ApiModel("微信unionId传输类")
public class WxUnionIdRegisterDTO {

    @ApiModelProperty("微信unionId")
    private String wxUnionId;

    @ApiModelProperty("电话号码")
    private String phone;

    @ApiModelProperty("姓名")
    private String name;
}
