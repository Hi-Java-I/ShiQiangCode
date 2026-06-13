package com.naiterui.ehp.bs.recommend.dto;


import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "保存预病历DTO")
public class AdvanceMedicalRecordDTO {

    @ApiModelProperty(value = "预病历Id")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "陪诊记录ID", required = true)
    @NotNull(message = "陪诊记录ID不能为空")
    private Long accompanyPatientsRecordId;

    @ApiModelProperty(value = "预病历类型1：西药联合，2：配方颗粒，3：用药建议", required = true)
    private Integer medicalRecordType;

    @ApiModelProperty(value = "中药开方参数")
    private ChineseMedicinePrescriptionAddVO chineseMedicinePrescriptionAddVO;

    @ApiModelProperty(value = "西药联合处方开方参数")
    private RecomParamVO recomParamVO;

    @ApiModelProperty(value = "开方埋点参数")
    private PrescriptionActionEventContent prescriptionActionEventContent;

    @ApiModelProperty(value = "预问诊小结")
    private AdvanceConsultationSummaryDTO consultationSummaryDTO;
}
