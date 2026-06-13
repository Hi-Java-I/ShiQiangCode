package com.drstrong.health.user.vo.activity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName OptionItem
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/7 14:29
 */
@Data
public class OptionItemVO implements Serializable {
    private static final long serialVersionUID = 202504071429523523L;

    @ApiModelProperty("选项显示文本")
    private String label;

    @ApiModelProperty("选项值")
    private String value;
}
