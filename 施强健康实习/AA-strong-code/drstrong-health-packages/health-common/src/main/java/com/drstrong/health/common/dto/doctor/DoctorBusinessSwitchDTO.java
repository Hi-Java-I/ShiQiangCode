package com.drstrong.health.common.dto.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DoctorBusinessSwitchDTO {
    @ApiModelProperty(value = "1：药房备注  2：锦旗  3：评价 4：收益提醒")
    private Integer switchType;

    @ApiModelProperty(value = "开关状态0：关，1：开")
    private Integer switchStatus;
}
