package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@ApiModel(description = "字段信息")
public class FieldInfoVO {
    @ApiModelProperty(value = "字段属性")
    private String fieldAttribute;
    @ApiModelProperty(value = "字段名称")
    private String fieldName;
    public FieldInfoVO(){}

}
