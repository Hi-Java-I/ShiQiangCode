package com.drstrong.health.cure.dto.appoint;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author wuheng
 * 获取部门排班
 */
@Data
@ApiModel
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DoctorDepartmentSchedulReqDTO implements Serializable {

    private static final long serialVersionUID = 3363499039117069557L;

    @ApiModelProperty("分院ID")
    private Long branchHospitalId;
    @ApiModelProperty("健康科室")
    private Integer departmentId;
    @ApiModelProperty("医生ID")
    private Long doctorId;

}
