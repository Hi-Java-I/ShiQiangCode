package com.naiterui.ehp.bs.doctor.vo.survey;

import java.io.Serializable;

import org.apache.commons.lang3.builder.ToStringBuilder;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SurveyGuideParamVO implements Serializable {

	private static final long serialVersionUID = 4771856535211771407L;

	@ApiModelProperty(value = "随访量表推送记录ID")
    private Long surveySendId;
	
    @ApiModelProperty(value = "指导建议")
    private String guidance;

    @ApiModelProperty(value = "群聊id")
    private Long groupId;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
    
}
