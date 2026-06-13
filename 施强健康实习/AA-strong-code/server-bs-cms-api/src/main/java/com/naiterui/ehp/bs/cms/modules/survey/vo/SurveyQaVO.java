package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author gaoliangliang
 * @date 2020/6/24 10:19 上午
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "随访量表问卷明细")
public class SurveyQaVO implements java.io.Serializable {

    private static final long serialVersionUID = -4458873048526761930L;
    /**
     * 问题类型:1.单选框，2.复选框，3.下拉框，4.日期，5.Email，6.数字，7.电话，8.多行文本，9.单行文本, 10 图片
     */
    @ApiModelProperty(value = "问题类型:1.单选框，2.复选框，3.下拉框，4.日期，5.Email，6.数字，7.电话，8.多行文本，9.单行文本, 10 图片")
    private int type;

    @ApiModelProperty(value = "问题")
    private String question;

    @ApiModelProperty(value = "答案")
    private List<String> answers;

}
