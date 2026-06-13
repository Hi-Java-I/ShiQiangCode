package com.drstrong.health.cure.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/12/14 10:01
 */
@Data
public class HospitalAppointmentStatisticsRequest implements Serializable {
    @ApiModelProperty(value = "医院id")
    private Long hospitalId;
    @ApiModelProperty(value = "科室id")
    private Long departmentId;
    @ApiModelProperty(value = "预约开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date beginTime;
    @ApiModelProperty(value = "预约结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endTime;
    /**
     * {@link com.drstrong.health.cure.enums.AppointmentStatisticsTypeEnum}
     */
    @ApiModelProperty(value = "查询类型")
    private Integer type;
}
