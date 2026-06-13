package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liping
 * @since 2022/1/12
 */
@Data
@ApiModel(value = "LabelAddRequest", description = "新增标签请求参数")
public class LabelAddRequest {

    @ApiModelProperty(value = "标签类型：0-系统标签，1-自定义标签", required = true)
    private Integer labelType;

    @ApiModelProperty(value = "标签模板，对应枚举值DoctorLabelEnum", required = true)
    private Integer labelTemplate;

    @ApiModelProperty(value = "标签名称", required = true)
    @NotNull(message = "标签名称不能为空")
    private String labelName;

    @ApiModelProperty("标签定义")
    @NotNull(message = "标签定义不能为空")
    private String labelDefinition;

    @ApiModelProperty("可见系统：1-销售端，2-CMS")
    private List<Integer> labelVisibleList;

}
