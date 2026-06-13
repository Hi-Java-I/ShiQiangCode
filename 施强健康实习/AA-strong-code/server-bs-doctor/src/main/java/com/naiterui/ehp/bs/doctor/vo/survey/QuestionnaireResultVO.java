package com.naiterui.ehp.bs.doctor.vo.survey;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @author: wuheng
 * @decription: 问卷结果
 * @date: 2025/8/4 11:25
 */
@Data
@ApiModel("问卷结果")
public class QuestionnaireResultVO implements Serializable {

    private static final long serialVersionUID = -3251109448865580980L;
    @ApiModelProperty("业务id")
    private String businessId;

    @ApiModelProperty("子类型1-随访问卷 ,3-健康新问卷")
    private Integer subBusinessType;

    @ApiModelProperty("动态表单")
    private String itemValue;

    @ApiModelProperty("动态表单填充信息")
    private String itemFillValue;

    @ApiModelProperty("动态表单名称")
    private String formName;
}
