package com.drstrong.health.user.vo.survery;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 随访量表问题选项表
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyQuestionVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "问题ID")
    private Long id;
    
    @ApiModelProperty(value = "问题")
    private String questionName;

    @ApiModelProperty(value = "问题类型: 0单选，1多选，2填空，3自动计算得分")
    private Integer questionType;

    @ApiModelProperty(value = "自动计算得分开始位置")
    private Integer autoScoreStart;

    @ApiModelProperty(value = "自动计算得分结束位置")
    private Integer autoScoreEnd;
    
    @ApiModelProperty(value = "问题选项列表")
    private List<SurveyOptionVO> options;
    
    @ApiModelProperty(value = "答案排序")
    private Integer answerOrder;

    @ApiModelProperty(value = "答案排序集合")
    private List<Integer> answerOrders;
    
    @ApiModelProperty(value = "答案详情")
    private String answerDetail;

    @ApiModelProperty(value = "答案得分")
    private Integer answerScore;

    @ApiModelProperty(value = "指导建议")
    private String guidance;

    @ApiModelProperty(value = "提交状态 3-已指导  0-未指导")
    private Integer guidanceStatus;
    
}