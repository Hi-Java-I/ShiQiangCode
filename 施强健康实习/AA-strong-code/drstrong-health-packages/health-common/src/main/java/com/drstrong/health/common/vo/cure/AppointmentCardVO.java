package com.drstrong.health.common.vo.cure;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/4/6
 */
@Data
public class AppointmentCardVO {

    @ApiModelProperty(value = "预约ID")
    private Integer reserveId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "医生头像URL")
    private String doctorHeadUrl;

    @ApiModelProperty(value = "就诊科室")
    private String department;

    @ApiModelProperty(value = "患者名称")
    private String patientName;

    @ApiModelProperty(value = "患者头像URL")
    private String patientHeadUrl;

    @ApiModelProperty(value = "就诊时间")
    private String reserveDate;

    @ApiModelProperty(value = "预约状态")
    private String reserveState;

    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "0-线下，1-线上")
    private Integer revisitType;
}
