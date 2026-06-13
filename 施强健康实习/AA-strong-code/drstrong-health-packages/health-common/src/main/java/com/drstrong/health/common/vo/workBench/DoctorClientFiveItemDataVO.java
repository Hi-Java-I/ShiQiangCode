package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("医生端五项数据")
public class DoctorClientFiveItemDataVO {

    @ApiModelProperty("患者数")
    private Integer patientCnt;

    @ApiModelProperty("有效患者数")
    private Integer effectivePatientCnt;

    @ApiModelProperty("医助服务人次")
    private Integer daServiceCnt;

    @ApiModelProperty("复诊确认数")
    private Integer followUpAppointmentConfirmCnt;

    @ApiModelProperty("复诊预约数")
    private Integer followUpAppointmentCnt;

    @ApiModelProperty("复诊数(线上+线下)")
    private Integer followUpCnt;

    @ApiModelProperty("处方数")
    private Integer prescriptionCnt;

    @ApiModelProperty("已购处方数")
    private Integer purchasedPrescriptionCnt;

    @ApiModelProperty("处方转化率")
    private BigDecimal preConversionRate;

}
