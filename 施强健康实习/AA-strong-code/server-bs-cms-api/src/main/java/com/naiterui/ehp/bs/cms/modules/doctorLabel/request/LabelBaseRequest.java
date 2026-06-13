package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/13
 */
@Data
@ApiModel(value = "LabelBaseRequest", description = "标签共用查询参数")
public class LabelBaseRequest {

    @ApiModelProperty(value = "标签id", required = true)
    private String labelId;

}
