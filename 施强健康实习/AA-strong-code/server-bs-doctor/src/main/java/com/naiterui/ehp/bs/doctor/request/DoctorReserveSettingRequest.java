package com.naiterui.ehp.bs.doctor.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2024/3/5
 */
@Data
@ApiModel(value = "DoctorReserveSettingRequest", description = "医生线下出诊设置保存请求类")
public class DoctorReserveSettingRequest {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "出诊时间变更标记")
    private boolean consultationTimeChangeFlag;

    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

    @ApiModelProperty(value = "预约挂号开关变更标记")
    private boolean registerFlagChangeFlag;

    @ApiModelProperty(value = "预约挂号开关：0-开，1-关")
    private Integer registerFlag;

    @ApiModelProperty(value = "限号阈值变更标记")
    private boolean registerLimitChangeFlag;

    @ApiModelProperty(value = "限号阈值")
    private Integer registerLimit;

}
