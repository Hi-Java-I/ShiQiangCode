package com.naiterui.ehp.bs.doctor.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/7/5
 */
@Data
@ApiModel(value = "DoctorUpdateConsultationTimeRequest", description = "医生线下出诊时间修改")
public class DoctorUpdateConsultationTimeRequest {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "出诊时间")
    private String consultationTime;

}
