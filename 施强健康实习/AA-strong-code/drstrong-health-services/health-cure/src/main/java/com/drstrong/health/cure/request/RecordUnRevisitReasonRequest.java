package com.drstrong.health.cure.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@Accessors(chain = true)
public class RecordUnRevisitReasonRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ID")
    @NotNull(message = "不能为空")
    private Long reserveId;

    @ApiModelProperty(value = "患者未复诊原因：1-疾病痊愈 2-已就医等待检查结果中 3-不认可医生医疗水平 4-就医费用高 5-治疗方案效果不显著 10-其他  英文逗号,分割")
    @NotEmpty(message = "患者未复诊原因不能为空")
    private String unRevisitReason;

    /**
     * 患者未复诊原因  补充说明
     */
    @ApiModelProperty(value = "患者未复诊原因  补充说明")
    private String unRevisitSupplement;


    @ApiModelProperty(value = "修改人")
    private Long updateBy;

}
