package com.naiterui.ehp.bs.recommend.vo.health;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/7/10
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class HealthPrescriptionVO {

    @ApiModelProperty(value = "健康辅助方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty("医生用户中心 id")
    private Long ucDoctorId;

    @ApiModelProperty("患者 id")
    private Long patientId;

    @ApiModelProperty("患者用户中心 id")
    private Long ucPatientId;

    @ApiModelProperty(value = "健康辅助方编号")
    private String serialNumber;

    @ApiModelProperty(value = "互联网医院id  1-海南 2-桐庐")
    private Integer agencyId;
    
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty("处方状态 0-未购 1-已购")
    private Integer status;
    
    @ApiModelProperty(value = "健康辅助方 商品列表")
    private List<HealthRecomDetailVO> detailVOS;

}
