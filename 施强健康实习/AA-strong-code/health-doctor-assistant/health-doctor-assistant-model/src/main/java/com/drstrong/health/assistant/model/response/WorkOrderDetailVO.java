package com.drstrong.health.assistant.model.response;

import com.drstrong.health.assistant.model.response.requireFollow.RequireFollowDetailVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Builder
@ApiModel("工单详情实体")
public class WorkOrderDetailVO implements Serializable {

    @ApiModelProperty("工单详情")
    private LeTaoWorkOrderVO workOrder;

    @ApiModelProperty("工单日志")
    private List<WorkOrderLogVO> logList;

    @ApiModelProperty("需求跟踪结果")
    private RequireFollowDetailVO requireFollowDetailVO;

}
