package cn.strong.letao.work.order.model.request.base;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderEventReq implements Serializable {

    @ApiModelProperty(value = "事件名称", required = true)
    String eventName;

    @ApiModelProperty("租户id 默认为1")
    Integer tenantId = 1;

    @ApiModelProperty(value = "唯一的事件请求id", required = true)
    Long requestId;

    @ApiModelProperty(value = "流程标题")
    private String processTitle;

    @ApiModelProperty(value = "原因")
    private String reason;
}
