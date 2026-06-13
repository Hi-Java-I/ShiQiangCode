package com.drstrong.health.common.dto.cure;

import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 患者认领处方 + 完善信息
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class PatientClaimPrescriptionDTO {

    @ApiModelProperty("完善患者信息相关数据")
    private RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO;

    @ApiModelProperty("处方认领相关数据")
    private PatientCommonHandleReq patientCommonHandleReq;

    @ApiModelProperty("治疗方案编号")
    private String prescriptionSn;

}
