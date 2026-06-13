package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @since 2022/1/12
 */
@Data
@ApiModel(value = "LabelEditRequest", description = "编辑标签请求参数")
public class LabelEditRequest extends LabelAddRequest {

    @ApiModelProperty(value = "标签id", required = true)
    private String labelId;

}
