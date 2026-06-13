package com.naiterui.ehp.bs.doctor.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/6/28
 */
@Data
@ApiModel(value = "DoctorVisitInfoVO", description = "医生出诊情况")
public class DoctorVisitInfoVO {

    @ApiModelProperty(value = "可预约时间")
    private Long visitTime;

    @ApiModelProperty(value = "已挂号人数")
    private Integer patientNum;

}
