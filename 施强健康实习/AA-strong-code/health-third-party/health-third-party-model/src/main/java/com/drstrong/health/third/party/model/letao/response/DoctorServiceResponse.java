package com.drstrong.health.third.party.model.letao.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoctorServiceResponse implements Serializable {

    private static final long serialVersionUID = 7301273489938979963L;

    @ApiModelProperty("医院id")
    private Long hospitalId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("评级")
    private String levelName;

    @ApiModelProperty("聊天患者数")
    private Integer chatPatientCnt;

    @ApiModelProperty("线上问诊患者数")
    private Integer onlineConsultPatientCnt;

    @ApiModelProperty("线下预约患者数")
    private Integer offlineReservePatientCnt;
}
