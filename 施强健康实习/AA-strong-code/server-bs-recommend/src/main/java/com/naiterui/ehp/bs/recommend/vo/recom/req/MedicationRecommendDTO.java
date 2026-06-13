package com.naiterui.ehp.bs.recommend.vo.recom.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class MedicationRecommendDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "诊断IDs")
    private List<Long> diagnosisIds;

    @ApiModelProperty(value = "药品ID")
    private List<Long> skuIds;

    @ApiModelProperty(value = "患者老id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;
}
