package com.naiterui.ehp.bs.cms.modules.recommend.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "诊断请求参数")
public class DiagnosisRequest {

    @ApiModelProperty(value = "处方类型", required = true)
    @NotNull(message = "处方类型不能为空")
    private Integer recomType;

    @ApiModelProperty(value = "搜索值")
    private String searchKey;

}
