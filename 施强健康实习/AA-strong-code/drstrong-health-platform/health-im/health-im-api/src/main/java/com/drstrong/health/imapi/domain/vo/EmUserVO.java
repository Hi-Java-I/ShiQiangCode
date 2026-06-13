package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmUserVO {
    /**
     * 用户id
     */
    @ApiModelProperty(value = "用户id")
    private String userId;


    /**
     * 医生用户中心id
     */
    @ApiModelProperty(value = "医生用户中心id")
    private Long ucDoctorId;

    /**
     * 是否在线
     */
    @ApiModelProperty(value = "是否在线")
    private Boolean online;
}
