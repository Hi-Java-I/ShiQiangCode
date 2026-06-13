package com.drstrong.health.cure.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wuheng
 * IM卡片入参
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
public class AppointImMsgReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("医生的ucUserId-优先传参")
    private Long ucDoctorId;
    @ApiModelProperty("医生ID")
    private Long patientUserId;
    @ApiModelProperty("群类型 0 三方 2 私聊")
    private Integer groupType;
}
