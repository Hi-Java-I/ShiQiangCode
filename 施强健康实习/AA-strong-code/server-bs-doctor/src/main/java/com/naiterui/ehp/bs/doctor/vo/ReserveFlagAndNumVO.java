package com.naiterui.ehp.bs.doctor.vo;

import com.fasterxml.jackson.annotation.JsonRawValue;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/7/6
 */
@Data
@ApiModel("预约开关状态和限号数量")
public class ReserveFlagAndNumVO {

    @ApiModelProperty(value = "是否是合作医院的医生")
    private Boolean isCooperationHospital;

    @ApiModelProperty(value = "预约挂号开关状态")
    private Boolean reserveFlag;

    @ApiModelProperty(value = "限号数量 0表示不限号")
    private Integer reserveNum;

    @JsonRawValue
    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

}
