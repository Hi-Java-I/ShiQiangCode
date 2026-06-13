package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author zkp
 * @Date 2022/8/5 15:56
 **/
@JsonIgnoreProperties(
        ignoreUnknown = true
)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MallPrescriptionBaseInfoDTO {

    @ApiModelProperty(value = "处方id")
    private Long prescriptionId;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty(value = "处方编号")
    private String serialNumber;

    @ApiModelProperty(value = "互联网医院id  1-海南 2-桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "处方类型 1-西药 2-中药")
    private Integer type;

    @ApiModelProperty("过期时间")
    private Date expireAt;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;
}
