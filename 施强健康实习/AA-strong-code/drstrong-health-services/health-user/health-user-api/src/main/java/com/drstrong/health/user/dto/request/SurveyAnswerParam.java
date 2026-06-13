package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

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

	@ApiModelProperty(value = "业务场景类型：2表示复诊提醒中的随访问卷")
	private Integer type;
}
