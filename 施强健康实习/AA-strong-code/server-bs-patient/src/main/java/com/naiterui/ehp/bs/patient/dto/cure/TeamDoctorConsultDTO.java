package com.naiterui.ehp.bs.patient.dto.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@ApiModel
@NoArgsConstructor
@AllArgsConstructor
public class TeamDoctorConsultDTO {

    /**
     * 医生用户中心id
     */
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    /**
     * 团队id
     */
    @ApiModelProperty("团队id")
    private Long teamId;

    /**
     * 问诊次数
     */
    @ApiModelProperty("问诊次数")
    private Integer consultCount;

}
