package com.drstrong.health.common.dto.doctorassistant;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CureReserveBdWorkOrderListDTO {
    @ApiModelProperty(value = "uc医生ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "复诊提醒构造bd工单的预约单信息")
    private List<CureReserveBdWorkOrderDTO> cureReserves;
}
