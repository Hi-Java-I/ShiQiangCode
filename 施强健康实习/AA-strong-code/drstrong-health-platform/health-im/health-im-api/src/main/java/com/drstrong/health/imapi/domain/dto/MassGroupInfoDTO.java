package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 群发群组查询条件
 */
@Data
@ApiModel("群发群组查询条件")
public class MassGroupInfoDTO {
    @ApiModelProperty("用户中心医生ID")
    private Long ucDoctorId;

    @ApiModelProperty("用户中心患者ID集合")
    private List<Long> ucPatientIdList;
}
