package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/1/13
 */
@Data
@ApiModel(description = "标签定义信息")
public class LabelDefInfoVO {

    @ApiModelProperty(value = "标签类型：0-系统标签，1-自定义标签")
    private Integer labelType;

    @ApiModelProperty(value = "标签名称")
    private String labelName;

    @ApiModelProperty(value = "标签定义")
    private String labelDefinition;

    @ApiModelProperty(value = "可见系统：1-销售端，2-CMS")
    private List<Integer> labelVisibleList;

}
