package com.naiterui.ehp.bs.patient.dto.bind;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2025/5/13 18:32
 */
@Data
public class ConsultDoctorTeamDTO implements Serializable {

    @ApiModelProperty(value = "医生团队id")
    private Long doctorTeamId;

    @ApiModelProperty(value = "项目")
    private String projectCode = "ACT_GNQ";

    @ApiModelProperty(value = "来源")
    private Integer bindSource;
}

