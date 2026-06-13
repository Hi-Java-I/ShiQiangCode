package com.drstrong.health.order.model.old.prescription.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/8/25 17:39
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("查询处方详情的入参")
public class QueryRecommendDetailRequest implements Serializable {
    private static final long serialVersionUID = -8045750460983671911L;

    @ApiModelProperty("中西药处方id")
    private Set<Long> prescriptionIds;

    @ApiModelProperty("中西药处方笺编码")
    private Set<String> serialNumbers;

    @ApiModelProperty("健康用品处方id")
    private Set<Long> healthPrescriptionIds;

    @ApiModelProperty("健康辅助方编码")
    private Set<String> healthSerialNumbers;
}
