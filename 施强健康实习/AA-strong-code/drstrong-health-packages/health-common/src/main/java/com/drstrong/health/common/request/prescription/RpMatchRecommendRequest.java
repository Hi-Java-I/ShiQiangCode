package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


/**
 * 药品匹配推荐查询
 *
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RpMatchRecommendRequest {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生用户ID")
    private Long doctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("患者用户ID")
    private Long patientId;

    @ApiModelProperty("rp药品")
    private List<RpMedicationInfoReq> rpMedicationInfos;

    @ApiModelProperty(value = "存在符合套餐", hidden = true)
    private Boolean existMatchPackage = Boolean.FALSE;

    @ApiModelProperty(value = "存在符合套餐编码", hidden = true)
    private List<String> existMatchPackageCodes;

    @ApiModelProperty(value = "存在符合推荐方", hidden = true)
    private Boolean existMatchRecommendPrescription = Boolean.FALSE;

    @ApiModelProperty(value = "存在符合推荐方", hidden = true)
    private List<String> existMatchRecommendPrescriptionSns;

    @ApiModelProperty("新收入模式传参")
    private Boolean newIncomeMode;

}
