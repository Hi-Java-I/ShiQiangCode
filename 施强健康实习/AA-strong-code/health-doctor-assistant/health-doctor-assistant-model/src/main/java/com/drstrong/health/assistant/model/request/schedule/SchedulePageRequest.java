package com.drstrong.health.assistant.model.request.schedule;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
@ApiModel("待办请求实体类")
public class SchedulePageRequest implements Serializable {

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

    @ApiModelProperty("用户中心id")
    @NotNull(message = "用户中心id不能为空")
    private Long ucOwnerId;

    @ApiModelProperty("日期，格式yyyy-MM-dd")
    @NotEmpty(message = "日期不能为空")
    private String date;

    @ApiModelProperty(value = "用户类型",hidden = true)
    private Integer ownerType;
}
