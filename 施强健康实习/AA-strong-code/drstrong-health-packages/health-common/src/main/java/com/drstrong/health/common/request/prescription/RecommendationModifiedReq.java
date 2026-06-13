package com.drstrong.health.common.request.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecommendationModifiedReq {

    @ApiModelProperty(value = "处方实例父编号")
    private String parentSn;

    @ApiModelProperty(value = "推荐方是否修改细则")
    private Map<String,RecommendationModifiedInfo> recommendationModifiedInfoMap;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RecommendationModifiedInfo {
        @ApiModelProperty("同一个父处方下该推荐方未修改数")
        private Integer notModifiedQuantity;
        @ApiModelProperty("同一个父处方下该推荐方修改数")
        private Integer modifiedQuantity;
        @ApiModelProperty("同一个父处方下该推荐方总数")
        private Integer totalQuantity;
    }
}
