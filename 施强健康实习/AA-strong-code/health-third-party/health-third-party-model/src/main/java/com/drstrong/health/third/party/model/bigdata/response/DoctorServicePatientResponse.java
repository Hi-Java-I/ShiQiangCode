package com.drstrong.health.third.party.model.bigdata.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class DoctorServicePatientResponse implements Serializable {

    private static final long serialVersionUID = 6030727518173684193L;

    @ApiModelProperty("医生id")
    private Long doctor_id;

    @ApiModelProperty("医生uc_id")
    private Long uc_doctor_id;

    @ApiModelProperty("服务类型:1是线下预约，2是复诊复购，3是患者关怀")
    private Integer service_type;

    @ApiModelProperty("患者id")
    private Long patient_id;

    @ApiModelProperty("患者uc_id")
    private Long uc_patient_id;

    @ApiModelProperty("服务日期")
    private LocalDate service_date;

}
