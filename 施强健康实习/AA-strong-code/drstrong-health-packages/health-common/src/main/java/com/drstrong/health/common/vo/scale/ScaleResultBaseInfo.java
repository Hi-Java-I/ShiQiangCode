package com.drstrong.health.common.vo.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表结果基础信息")
public class ScaleResultBaseInfo {

    @ApiModelProperty(value = "量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty(value = "量表结果url")
    private String scaleResultUrl;

    @ApiModelProperty(value = "量表结果明细")
    private List<Item> resultList;

    @ApiModelProperty(value = "量表结果标题")
    private String scaleResultTitle;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("结果明细")
    public static class Item implements Serializable {

        private String label;

        private String value;

        private String tips;

    }
}
