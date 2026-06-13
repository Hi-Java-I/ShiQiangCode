package com.drstrong.health.common.request.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 获取排班信息请求参数
 *
 * @Author: zsy
 * @Date: 2024/12/5 11:30
 */
@Data
public class HospitalClinicScheduleRequest extends HospitalBaseRequest implements Serializable {
    @ApiModelProperty(value = "号源开始时间")
    private String sourceStartTime;
    @ApiModelProperty(value = "号源结束时间")
    private String sourceEndTime;
    @ApiModelProperty(value = "上午下午ID 0-上午,1-下午,2-全天")
    private String amPmId;
    @ApiModelProperty(value = "科室ID")
    private String departmentId;
    @ApiModelProperty(value = "医生ID")
    private String doctorId;
    @ApiModelProperty(value = "诊室ID")
    private String clinicId;
}
