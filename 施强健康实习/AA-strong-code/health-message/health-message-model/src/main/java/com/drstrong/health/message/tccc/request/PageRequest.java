package com.drstrong.health.message.tccc.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author lx
 * @date 2023/2/1 10:49
 */
@Data
@ApiModel("分页请求Request")
public class PageRequest {

    @ApiModelProperty(value = "第几页", required = true)
    @NotNull(message = "页码不能为空")
    private Integer pageNo;

    @ApiModelProperty(value = "每页多少条", required = true)
    @NotNull(message = " 每页多少条不能为空")
    private Integer pageSize;
}
