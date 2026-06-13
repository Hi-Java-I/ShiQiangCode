package com.drstrong.health.common.request;

import com.drstrong.health.common.utils.DateUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class DiseaseCourseCycleQueryReq {

    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty(value = "周期开始-开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date cycleStartBeginTime;

    @ApiModelProperty(value = "周期开始-结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date cycleStartEndTime;

    @ApiModelProperty(value = "周期结束-开始时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date cycleEndBeginTime;

    @ApiModelProperty(value = "周期结束-结束时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME_FORMAT, timezone = "GMT+8")
    private Date cycleEndEndTime;

    @ApiModelProperty(value = "全病程周期状态：0-进行中,1-已结束'")
    private Integer cycleStatus;

    @ApiModelProperty(value = "全病程周期ids")
    private List<Long> diseaseCourseCycleIds;
}
