package com.naiterui.ehp.bs.cms.modules.oms.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/12/14 14:46
 */
@Data
public class HospitalAppointmentStatisticsRequest implements Serializable {
    @ApiModelProperty(value = "医院id")
    private Long hospitalId;
    @ApiModelProperty(value = "科室id")
    private Long departmentId;
    @ApiModelProperty(value = "预约开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date beginTime;
    @ApiModelProperty(value = "预约结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date endTime;
    /**
     * 1：医院 2：科室 3：医生
     */
    @ApiModelProperty(value = "查询类型")
    private Integer type;
}
