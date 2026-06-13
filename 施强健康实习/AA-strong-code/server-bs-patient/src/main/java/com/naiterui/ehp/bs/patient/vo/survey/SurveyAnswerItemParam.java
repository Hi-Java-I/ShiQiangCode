package com.naiterui.ehp.bs.patient.vo.survey;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 随访量表回答项
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyAnswerItemParam {
	
	@ApiModelProperty(value = "问题ID")
    private Long questionId;

	@ApiModelProperty(value = "答案排序")
    private Integer answerOrder;
	
	@ApiModelProperty(value = "答案详情")
    private String answerDetail;

	@ApiModelProperty(value = "答案得分")
    private Integer answerScore;
	
}
