package com.drstrong.health.third.party.model.bigdata.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class DaServiceDoctorResponse implements Serializable {

    private static final long serialVersionUID = 121809495003898257L;

    @ApiModelProperty("医生uc_id")
    private Long uc_doctor_id;


    @ApiModelProperty("健管用户中心id")
    private Long uc_user_id;

}
