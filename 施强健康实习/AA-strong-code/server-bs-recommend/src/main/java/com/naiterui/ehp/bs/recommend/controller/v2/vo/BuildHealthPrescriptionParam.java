package com.naiterui.ehp.bs.recommend.controller.v2.vo;

import com.naiterui.ehp.bp.bo.doctor.RecomDoctorBO;
import com.naiterui.ehp.bp.bo.doctor.RecomPatientBO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionParam;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionResultVO;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author: zkp
 * @date: 2021/12/27
 */

@Accessors(chain = true)
@Data
public class BuildHealthPrescriptionParam {

    private List<SkuInfo> items;
    private List<HealthPrescriptionResultVO> resultList;
    private RecomDoctorBO doctorInfo;
    private RecomPatientBO patientInfo;


    private Long doctorId;
    private Long patientId;

    private Long ucDoctorId;
    private Long ucPatientId;

    private Integer agencyId;

    private HealthPrescriptionParam param;

    private Long totalPrice;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;
}
