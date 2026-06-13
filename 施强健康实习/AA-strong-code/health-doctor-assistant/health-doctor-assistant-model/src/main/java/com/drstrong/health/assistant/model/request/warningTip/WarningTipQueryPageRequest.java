package com.drstrong.health.assistant.model.request.warningTip;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @version 1.0
 * @title QueryPageRequest
 * @description
 * @create 2023/11/23
 */
@Data
@ApiModel("预警分页查询请求实体类")
public class WarningTipQueryPageRequest {

    @ApiModelProperty("页码")
    private Integer pageNo = 1;

    @ApiModelProperty("页码大小")
    private Integer pageSize = 20;

    @ApiModelProperty("开始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty("预警类型")
    private Integer warningType;

}
