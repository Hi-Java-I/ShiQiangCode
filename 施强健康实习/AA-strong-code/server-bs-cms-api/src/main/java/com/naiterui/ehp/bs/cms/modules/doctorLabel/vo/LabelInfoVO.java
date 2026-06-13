package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(description = "标签信息")
public class LabelInfoVO {
    @ApiModelProperty(value = "labelId")
    private String labelId;
    @ApiModelProperty(value = "标签名称")
    private String labelName;

}
