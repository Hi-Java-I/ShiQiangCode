package com.naiterui.ehp.bs.emr.vo.offlinecase;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

@Data
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SupplementMedicalRecordOperationVO {

    @ApiModelProperty("线下病历id")
    private String patientDiseaseId;

    @ApiModelProperty("编辑权限 0-无  1-有")
    private Integer updatePermission;

    @ApiModelProperty("删除权限 0-无  1-有")
    private Integer removePermission;

}
