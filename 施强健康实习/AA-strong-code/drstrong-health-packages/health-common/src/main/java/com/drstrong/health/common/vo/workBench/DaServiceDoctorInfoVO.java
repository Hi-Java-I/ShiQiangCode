package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 复诊预约列表
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DaServiceDoctorInfoVO extends FiveItemDataDoctorInfoVO{

    @ApiModelProperty("BD服务医生次数")
    private Integer bdServiceDoctorCnt;

    @ApiModelProperty("BD服务患者人次")
    private Integer bdServicePatientCnt;

    @ApiModelProperty("健管服务医生次数")
    private Integer daServiceDoctorCnt;

    @ApiModelProperty("健管服务患者人次")
    private Integer daServicePatientCnt;

}
