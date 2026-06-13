package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.List;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * 随访量表推送分页数据
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveySendPageVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "问题列表")
    private List<SurveyQuestionVO> questions;
    
    @ApiModelProperty(value = "推送分页数据")
    private PageVO<SurveySendVO> sendPage;
    
}
