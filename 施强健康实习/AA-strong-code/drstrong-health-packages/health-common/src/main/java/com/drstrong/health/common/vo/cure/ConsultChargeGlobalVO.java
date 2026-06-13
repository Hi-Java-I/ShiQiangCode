package com.drstrong.health.common.vo.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ConsultChargeGlobalVO {
    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("用户中心的医生用户ID")
    private Long ucDoctorId;

    @ApiModelProperty("门诊患者首次免费开关 1:打开 0:关闭")
    private Integer firsCureFree;

    @ApiModelProperty("医生发起问诊默认免费开关 1:打开 0:关闭")
    private Integer doctorAddCureFree;

    @ApiModelProperty("uc doctor ids")
    private List<Long> ucDoctorIds;

    @ApiModelProperty("doctor ids")
    private List<Long> doctorIds;
}
