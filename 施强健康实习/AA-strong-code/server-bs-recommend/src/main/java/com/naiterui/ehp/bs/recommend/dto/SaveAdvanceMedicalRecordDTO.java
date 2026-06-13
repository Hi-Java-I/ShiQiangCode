package com.naiterui.ehp.bs.recommend.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/11/19 10:25
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class SaveAdvanceMedicalRecordDTO implements Serializable {

    @ApiModelProperty("预病例记录ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("是否自动审核预病例")
    private Boolean autoAdvanceMedicalRecord;

    @ApiModelProperty(value = "陪诊记录ID")
    private Long accompanyPatientsRecordId;
}
