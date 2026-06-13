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
@ApiModel("erpId传输类")
public class ErpIdRegisterDTO {

    @ApiModelProperty("erpId")
    private String erpId;

    @ApiModelProperty("姓名")
    private String name;
}
