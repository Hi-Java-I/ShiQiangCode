package com.naiterui.ehp.bs.patient.dto.cure;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel
public class SimpleConsultInfoDTO {

    @ApiModelProperty("问诊id")
    private Long cureConsultId;

    @ApiModelProperty("ucPatientId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊自动结束、3超时自动取消，4医生手动取消，5待接诊，21医生主动关闭，22医生拒诊，23医生超时未接诊")
    private Integer consultStatus;

}
