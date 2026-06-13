package com.naiterui.ehp.bs.patient.vo.survey;

import java.util.List;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表回答提交参数
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyAnswerParam {
	
	@ApiModelProperty(value = "随访量表推送记录ID")
    private Long surveySendId;
	
	@ApiModelProperty(value = "填写随访量表开始时间")
    private Long writingStartTime;

	@ApiModelProperty(value = "随访量表回答项列表")
	private List<SurveyAnswerItemParam> items;
	
}
