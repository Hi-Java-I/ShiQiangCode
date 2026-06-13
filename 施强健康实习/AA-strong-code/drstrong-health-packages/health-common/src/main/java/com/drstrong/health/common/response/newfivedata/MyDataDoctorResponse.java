package com.drstrong.health.common.response.newfivedata;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MyDataDoctorResponse {

    @ApiModelProperty("接诊数")
    private Integer waitCureCnt;

    @ApiModelProperty("有效患者数")
    private Integer effectivePatientCnt;

    @ApiModelProperty("患者数")
    private Integer patientCnt;

    @ApiModelProperty("医助服务患者人次")
    private Integer bdServiceCnt;

    @ApiModelProperty("确认复诊数")
    private Integer confirmFollowUpCnt;

    @ApiModelProperty("复诊预约数")
    private Integer followUpAppointmentCnt;

    @ApiModelProperty("复诊数")
    private Integer followUpCnt;

    @ApiModelProperty("已购处方数")
    private Integer recomBuyCnt;

    @ApiModelProperty("开具处方数")
    private Integer recomCnt;

    public static MyDataDoctorResponse buildDefaultValue() {
        return MyDataDoctorResponse.builder()
                .waitCureCnt(0)
                .effectivePatientCnt(0)
                .patientCnt(0)
                .bdServiceCnt(0)
                .confirmFollowUpCnt(0)
                .followUpAppointmentCnt(0)
                .followUpCnt(0)
                .recomBuyCnt(0)
                .recomCnt(0)
                .build();
    }
}
