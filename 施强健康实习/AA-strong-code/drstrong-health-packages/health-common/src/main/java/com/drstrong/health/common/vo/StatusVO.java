package com.drstrong.health.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liuyi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StatusVO {

    @ApiModelProperty("状态码")
    private Integer code;

    @ApiModelProperty("状态信息")
    private String msg;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者ucId")
    private Long patientUcUserId;

    @ApiModelProperty("陪诊列表id")
    private Long accompanyPatientsRecordId;
}
