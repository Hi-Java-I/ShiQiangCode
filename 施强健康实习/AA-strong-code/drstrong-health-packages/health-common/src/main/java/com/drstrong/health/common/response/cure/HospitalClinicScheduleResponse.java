package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 医院排班信息
 *
 * @Author: zsy
 * @Date: 2024/12/5 10:49
 */
@Data
public class HospitalClinicScheduleResponse implements Serializable {
    @ApiModelProperty(value = "科室名称")
    private String departmentName;
    @ApiModelProperty(value = "诊室名称")
    private String clinicName;
    @ApiModelProperty(value = "诊室ID")
    private String clinicId;
    @ApiModelProperty(value = "挂号费")
    private String registrationFee;
    @ApiModelProperty(value = "科室ID")
    private String departmentId;
    @ApiModelProperty(value = "上午下午ID")
    private String amPmId;
    @ApiModelProperty(value = "排班数量")
    private String scheduleCount;
    @ApiModelProperty(value = "排班开始时间")
    private String scheduleStartTime;
    @ApiModelProperty(value = "医生名称")
    private String doctorName;
    @ApiModelProperty(value = "排班日期")
    private String shiftScheduleDate;
    @ApiModelProperty(value = "是否开放")
    private String isOpen;
    @ApiModelProperty(value = "排班类型")
    private String scheduleType;
    @ApiModelProperty(value = "医生ID")
    private String doctorId;
    @ApiModelProperty(value = "排班ID")
    private String shiftScheduleId;
    @ApiModelProperty(value = "排班结束时间")
    private String scheduleEndTime;
    @ApiModelProperty(value = "已挂号数量")
    private String registeredCount;
}
