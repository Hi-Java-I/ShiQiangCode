package com.drstrong.health.common.im;

import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentRegisterMessage implements ImMessage {

    @ApiModelProperty(value = "预约ID")
    private Long reserveId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "部门名称")
    private String departmentName;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "就诊时间")
    private String reserveDate;

}
