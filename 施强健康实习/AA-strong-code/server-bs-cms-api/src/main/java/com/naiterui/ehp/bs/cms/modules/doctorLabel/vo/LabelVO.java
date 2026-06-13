package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/1/12
 */
@ApiModel(value = "医生标签VO")
@Data
public class LabelVO {

    @ApiModelProperty("标签id")
    private String labelId;

    @ApiModelProperty("标签名称")
    private String labelName;

    @ApiModelProperty("医生数")
    private Integer doctorNum;

    @ApiModelProperty("创建人")
    private String createdBy;

    @ApiModelProperty("创建时间")
    private String createdAt;

    @ApiModelProperty("更新时间")
    private String changedAt;

    @ApiModelProperty("标签类型:0-系统标签，1-自定义标签")
    private Integer labelType;

    @ApiModelProperty("标签定义")
    private String labelDefinition;

    @ApiModelProperty(value = "可见系统str：1-销售端，2-CMS", hidden = true)
    private String labelVisible;

    @ApiModelProperty("可见系统list：1-销售端，2-CMS")
    private List<Integer> labelVisibleList;

}
