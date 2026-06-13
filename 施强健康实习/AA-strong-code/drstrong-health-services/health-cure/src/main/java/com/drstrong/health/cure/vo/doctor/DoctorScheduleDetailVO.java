package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author: wuheng
 * @decription:  排班信息
 * @date: 2024/12/6 15:46
 */
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class DoctorScheduleDetailVO implements Serializable {
    private static final long serialVersionUID = -5104998311732668421L;

    @ApiModelProperty("科室名称")
    private String departmentName;
    @ApiModelProperty("诊室名称")
    private String clinicName;
    @ApiModelProperty("诊室ID")
    private String clinicId;
    @ApiModelProperty("挂号费")
    private String registrationFee;
    @ApiModelProperty("科室ID")
    private String departmentId;
    @ApiModelProperty("上午下午ID  0-上午 1-下午")
    private String amPmId;
    @ApiModelProperty("排班数量")
    private String scheduleCount;
    @ApiModelProperty("排班开始时间")
    private String scheduleStartTime;
    @ApiModelProperty("医生名称")
    private String doctorName;
    @ApiModelProperty("是否开放 0-停诊 1-开放")
    private String isOpen;
    @ApiModelProperty("排班类型0-普通门诊；1-急诊；2-副主任；3-主任；4-名医；5-夜间特需")
    private String scheduleType;
    @ApiModelProperty("医生ID")
    private String doctorId;
    @ApiModelProperty("排班ID")
    private String shiftScheduleId;
    @ApiModelProperty("排班结束时间")
    private String scheduleEndTime;
    @ApiModelProperty("已挂号数量")
    private String registeredCount;
    @ApiModelProperty("余号")
    private String surplusCount;

}
