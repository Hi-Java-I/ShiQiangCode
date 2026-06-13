package com.drstrong.health.assistant.model.request.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class BatchDealSubTaskRequest implements Serializable {

    private static final long serialVersionUID = 1925324090739078434L;
    @ApiModelProperty(value = "任务ID")
    private List<Long> orderList;

    @ApiModelProperty(value = "状态 2 完成  3 失效")
    private Integer status;

    @ApiModelProperty("业务类型")
    private Integer type;


}