package com.drstrong.health.order.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecomMaxPayTimeVO implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty(value = "最大支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date maxPayTime;

    @ApiModelProperty(value = "最大支付时间对应的订单的创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderCreatTime;

}
