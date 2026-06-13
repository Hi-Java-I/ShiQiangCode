package com.naiterui.ehp.bs.patient.vo.consult;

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
public class TeamDoctorConsultVO {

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
     * 是否可问诊
     */
    @ApiModelProperty("是否可问诊")
    private Boolean whetherConsult;

}
