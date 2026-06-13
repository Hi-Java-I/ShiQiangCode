package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 随访量表发送信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午8:57
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendSurveyInfoVO implements Serializable {
    private static final long serialVersionUID = 4651353567343263589L;
    @ApiModelProperty(value = "问卷ID")
    private Long surveyId;
    @ApiModelProperty(value = "问卷发送记录ID")
    private Long surveySendId;
    @ApiModelProperty(value = "问卷名称")
    private String name;
    @ApiModelProperty(value = "发送时间")
    private String sendTime;
    @ApiModelProperty(value = "填写时间")
    private String writeTime;
    @ApiModelProperty(value = "状态(0,待发送，1，已发送，2，已填写，3，已指导)")
    private Integer status;
    @ApiModelProperty(value = "所属计划名称")
    private String planName;
    @ApiModelProperty(value = "计划执行次数信息")
    private String executionNumber;
    @ApiModelProperty(value = "量表类型(1,随访计划;2,问卷)")
    private Integer type;
    @JsonIgnore
    private Integer planDay;
    @JsonIgnore
    private Long planId;
    @JsonIgnore
    private Integer planNumber;
}
