package cn.strong.letao.work.order.model.request.task;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class BaseTaskEventReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "用户ID", required = true)
    private Long userId;

    @ApiModelProperty(value = "机构ID", required = true)
    private Long orgRootId;

    @ApiModelProperty(value = "系统来源", required = true)
    private Long systemSource;

    @ApiModelProperty(value = "任务事件枚举值", required = true)
    private TaskEventEnum taskEventEnum;

    @ApiModelProperty(value = "任务ID", required = true)
    private Long taskId;

    @ApiModelProperty(value = "任务类型")
    private Long taskTypeId;

    @ApiModelProperty(value = "任务配置", required = true)
    private TaskConfig taskConfig;
}
