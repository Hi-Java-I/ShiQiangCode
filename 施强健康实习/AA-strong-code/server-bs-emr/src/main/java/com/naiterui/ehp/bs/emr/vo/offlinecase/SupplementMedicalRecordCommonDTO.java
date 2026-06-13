package com.naiterui.ehp.bs.emr.vo.offlinecase;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import javax.validation.constraints.NotNull;

@Slf4j
@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplementMedicalRecordCommonDTO {

    @ApiModelProperty("线下病例ID")
    @NotNull(message = "线下病例ID不能为空")
    private String patientDiseaseId;

    @ApiModelProperty("当前用户id  前端不需要传")
    private Long currentUcUserId;

    @ApiModelProperty("当前用户角色  前端不需要传")
    private Integer currentRole;

}
