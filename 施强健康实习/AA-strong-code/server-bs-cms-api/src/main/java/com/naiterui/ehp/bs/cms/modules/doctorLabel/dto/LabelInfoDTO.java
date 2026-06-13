package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/18
 */
@Data
public class LabelInfoDTO {

    @ApiModelProperty(value = "标签类型：0 系统标签， 1 自定义标签")
    private Integer labelType;

    @ApiModelProperty(value = "标签状态：0 正常， 1 禁用")
    private Integer labelStatus;

    @ApiModelProperty(value = "开始时间")
    private String startDate;

    @ApiModelProperty(value = "结束时间")
    private String endDate;

    @ApiModelProperty(value = "标签名")
    private String labelName;

}
