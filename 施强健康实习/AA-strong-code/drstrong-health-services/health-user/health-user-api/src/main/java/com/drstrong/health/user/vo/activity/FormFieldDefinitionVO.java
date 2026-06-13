package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @ClassName FormFieldDefinition
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/7 14:28
 */
@Data
public class FormFieldDefinitionVO implements Serializable {
    private static final long serialVersionUID = 202504071428523523L;

    @ApiModelProperty("字段名")
    private String field;

    @ApiModelProperty("组件类型，例如：string, number, select, date, textarea，input，custom 等")
    private String type;

    @ApiModelProperty("字段显示名称")
    private String label;

    @ApiModelProperty("是否必填")
    private boolean required = false;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty("输入提示/placeholder")
    private String placeholder;

    @ApiModelProperty("校验，手机号、身份证等正则匹配")
    private String verify;

    @ApiModelProperty("选项（用于select、radio、checkbox等类型）")
    private List<OptionItemVO> options;
}
