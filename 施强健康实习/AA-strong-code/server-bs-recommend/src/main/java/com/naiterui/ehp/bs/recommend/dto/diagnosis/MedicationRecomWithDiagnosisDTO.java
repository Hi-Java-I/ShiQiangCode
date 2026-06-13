package com.naiterui.ehp.bs.recommend.dto.diagnosis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/7/9 9:54
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class MedicationRecomWithDiagnosisDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("处方id")
    private Long recommendId;
    @ApiModelProperty("处方编号")
    private String recommendSerialNumber;
    @ApiModelProperty("处方类型")
    private Integer recomType;
    @ApiModelProperty("创建时间")
    private Date createdAt;
    @ApiModelProperty("诊断id")
    private Long diagnosisId;
    @ApiModelProperty("诊断类型")
    private Integer diagnosisType;
    @ApiModelProperty("诊断名称")
    private String diagnosisName;
}
