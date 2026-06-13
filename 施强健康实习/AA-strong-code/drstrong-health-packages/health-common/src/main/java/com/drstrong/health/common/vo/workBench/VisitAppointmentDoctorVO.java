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
public class VisitAppointmentDoctorVO extends FiveItemDataDoctorInfoVO{

    @ApiModelProperty("预约线上复诊数")
    private Integer appointmentOnlineCnt;

    @ApiModelProperty("预约线下复诊数")
    private Integer appointmentOfflineCnt;

    @ApiModelProperty("复诊确认数")
    private Integer appointmentConfirmCnt;
}
