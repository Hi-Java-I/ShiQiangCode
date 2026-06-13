package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * @author liuyi
 */
@Data
@ApiModel("服务事项保存Request")
public class CdrMattersSaveRequest {

    @ApiModelProperty("通话记录ID")
    @NotNull(message = "通话记录ID不能为空")
    private Long cdrId;

    @NotNull(message = "服务事项不能为空")
    @ApiModelProperty("服务事项")
    private String serviceMatters;

    @ApiModelProperty("备注")
    @Size(max = 200, message = "服务事项不能超过200个字")
    private String mattersRemark;
}
