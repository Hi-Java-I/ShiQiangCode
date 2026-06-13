package com.drstrong.health.common.response.cooperation;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class DoctorCooperationInfoResponse {

    @ApiModelProperty("合作模式 0-医院合作 1-科室合作 2-个人合作")
    private Integer configType;

    @ApiModelProperty("合作id")
    private Long cooperationId;

    @ApiModelProperty("合作名称")
    private String cooperationName;
}
