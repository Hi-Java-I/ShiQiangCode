package com.naiterui.ehp.bs.cms.modules.recommend.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Set;

@Data
@ApiModel(value = "智能处方分析请求参数")
public class IntelligenceRecomRequest {

    @ApiModelProperty(value = "诊断ID集合（多选）", required = true)
    @NotNull(message = "诊断ID集合不能为空")
    private Set<Long> diagnosisIdList;

    @ApiModelProperty(value = "处方ID集合", hidden = true)
    private Set<Long> recomIdList;

    @ApiModelProperty(value = "开始时间：格式YYYY-MM-DD", required = true)
    @NotNull(message = "开始时间不能为空")
    private String startDate;

    @ApiModelProperty(value = "结束时间：格式YYYY-MM-DD", required = true)
    @NotNull(message = "结束时间不能为空")
    private String endDate;

    @ApiModelProperty(value = "所属互联网医院ID：1-海南 2-桐庐")
    private Integer agencyId;

}
