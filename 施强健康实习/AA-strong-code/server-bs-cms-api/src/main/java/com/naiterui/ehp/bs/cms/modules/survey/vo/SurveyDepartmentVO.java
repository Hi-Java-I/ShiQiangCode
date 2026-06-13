package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;

import lombok.Data;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午4:17
 * @since 1.0.0
 */
@Data
public class SurveyDepartmentVO implements Serializable {
    private static final long serialVersionUID = -4673427218414706348L;

    @ApiModelProperty(value = "科室id")
    private Integer id;
    
    @ApiModelProperty(value = "科室名称")
    private String name;
    
    @ApiModelProperty(value = "随访量表ID")
    private Long surveyId;
    
}
