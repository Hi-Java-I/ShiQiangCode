package com.drstrong.health.cure.vo.doctor;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author: wuheng
 * @decription:  门诊排班信息
 * @date: 2024/12/6 15:46
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DoctorDepartmentScheduleVO implements Serializable {
    private static final long serialVersionUID = -5104998311732668421L;

    @ApiModelProperty("科室名称")
    private String departmentName;
    @ApiModelProperty("科室ID")
    private String departmentId;
    @ApiModelProperty("挂号费")
    private String amRegistrationFee;
    @ApiModelProperty("排班明细")
    private List<DoctorScheduleWeekVO> doctorScheduleVOList;
}
