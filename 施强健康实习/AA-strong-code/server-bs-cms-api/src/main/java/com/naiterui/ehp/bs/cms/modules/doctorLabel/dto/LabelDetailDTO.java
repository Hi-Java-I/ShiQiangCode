package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/17
 */
@Data
public class LabelDetailDTO {

    @ApiModelProperty(value = "标签id")
    private String labelId;

    @ApiModelProperty(value = "标签状态：0 正常， 1 禁用")
    private Integer labelStatus;

}
