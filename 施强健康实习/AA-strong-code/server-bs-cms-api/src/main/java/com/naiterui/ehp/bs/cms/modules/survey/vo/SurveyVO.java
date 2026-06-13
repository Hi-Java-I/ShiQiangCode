package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import io.swagger.annotations.ApiModelProperty;

/**
 * <pre>
 * 问卷调查信息
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/23 下午2:06
 * @since 1.0.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SurveyVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "问卷ID")
    private Long id;
    
    @ApiModelProperty(value = "名称")
    private String name;
    
    @ApiModelProperty(value = "url")
    private String url;
    
    @ApiModelProperty(value = "发送方式：0-手动，非0-自动：发送日偏移")
    private Integer sendMethod;
    
    @ApiModelProperty(value = "随访量表说明")
    private String description;
    
    @ApiModelProperty(value = "温馨提醒")
    private String warmReminder;
    
    @ApiModelProperty(value = "发送次数")
    private Integer sendCount;
    
    @ApiModelProperty(value = "患者提交次数")
    private Integer submitCount;
    
    @ApiModelProperty(value = "医生回复次数")
    private Integer guideCount;
    
    @ApiModelProperty(value = "患者提交率")
    private String submitRate;
    
    @ApiModelProperty(value = "医生回复率")
    private String guideRate;
    
    @ApiModelProperty(value = "科室信息")
    private List<SurveyDepartmentVO> departments;

    @ApiModelProperty(value = "0-普通量表 1-临观量表")
    private Integer clinicalFlag;
    
}
