package com.drstrong.health.user.dto.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description DoctorPaVO
 * @since 2025/3/18
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorProjectPatientVO implements Serializable {

    private static final long serialVersionUID = -1L;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UCID")
    private Long patientUcId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别(0-女,1-男)")
    private Integer gender;

    @ApiModelProperty("患者年龄")
    private Integer age;

    @ApiModelProperty("患者头像")
    private String headUrl;

    @ApiModelProperty("是否填写量表(0未填写 1已填写)")
    private Integer scaleStatus;

    @ApiModelProperty("临观组ID")
    private Long groupId;

}
