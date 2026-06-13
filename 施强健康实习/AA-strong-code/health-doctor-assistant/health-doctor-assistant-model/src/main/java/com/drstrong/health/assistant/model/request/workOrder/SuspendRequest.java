package com.drstrong.health.assistant.model.request.workOrder;

import com.drstrong.health.common.mq.workOrder.base.RollbackDoingWorkOrderMqMsg;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("挂起工单请求类")
public class SuspendRequest {

    public static final int SUSPEND_TAG_OFF = 0;
    public static final int SUSPEND_TAG_ON = 1;
    public static final int SUSPEND_TAG_AUTO = 2;
    public static final String SYSTEM = "系统";

    @ApiModelProperty(value = "工单IDS")
    @NotNull(message = "工单IDS")
    private List<Long> workOrderIds;

    @ApiModelProperty("挂起状态：0-取消挂起；1-健管挂起；2-自动挂起")
    @NotNull(message = "挂起操作不能为空")
    private Integer suspendTag;

    @ApiModelProperty(value = "姓名")
    private String operationName = SYSTEM;

    @ApiModelProperty(value = "操作行为")
    private Integer operateAction;

    @ApiModelProperty(value = "操作行为")
    private String operationDetail;

    @ApiModelProperty(value = "3小时未处理回滚参数")
    private List<RollbackDoingWorkOrderMqMsg> rollbackDoingWorkOrderMqMsgList;

}
