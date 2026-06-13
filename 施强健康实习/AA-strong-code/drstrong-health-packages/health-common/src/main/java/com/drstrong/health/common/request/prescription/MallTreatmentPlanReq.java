package com.drstrong.health.common.request.prescription;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MallTreatmentPlanReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("处方ID")
    private List<MallPrescriptionReq> mallPrescriptionReqList;

    @ApiModelProperty("处方类型:1-西药,2-中药,3-健康辅助方")
    private Long ucDoctorId;

}