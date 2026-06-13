package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("随访量表问卷结果")
public class SurveyResultVO implements java.io.Serializable {

    private static final long serialVersionUID = -3324264615765567848L;
    @ApiModelProperty(value = "问卷发送记录id")
    private Long recordId;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "问卷时间")
    private Date createdAt;

    @ApiModelProperty(value = "标题 ")
    private String formName;

    @ApiModelProperty(value = "问题答案详情")
    private List<SurveyQaVO> qaList;
}
