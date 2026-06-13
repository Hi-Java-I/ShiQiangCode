package com.drstrong.health.common.response.hospital.followup;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;


/**
 * 阶段内容信息
 * @author wuheng
 */
@Data
@Accessors(chain = true)
@ApiModel("阶段内容信息")
public class PhaseContentItemResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("排序")
    private Integer followupItemSequence;
    @ApiModelProperty("动态表单")
    private String itemValue;
    @ApiModelProperty("动态表单填充信息")
    private String itemFillValue;
    @ApiModelProperty("动态表单名称信息")
    private String formName;

}
