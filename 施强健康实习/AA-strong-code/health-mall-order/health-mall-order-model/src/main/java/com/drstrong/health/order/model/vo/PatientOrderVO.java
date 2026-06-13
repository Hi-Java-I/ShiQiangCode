package com.drstrong.health.order.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description PatientOrderVO
 * @since 2024/1/9
 */
@Data
@Builder
public class PatientOrderVO implements Serializable {

    @ApiModelProperty("患者的ID")
    private Long patientId;

    @ApiModelProperty("医生的ID")
    private Long doctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("最新问诊时间")
    private Date cureTime;

    @ApiModelProperty("最新订单时间")
    private Date orderTime;

    @ApiModelProperty("订单结束时间")
    private Date orderEndTime;

    @ApiModelProperty("所属互联网医院id")
    private Integer agencyId;

    @ApiModelProperty("处方ID")
    private Long recomId;

}
