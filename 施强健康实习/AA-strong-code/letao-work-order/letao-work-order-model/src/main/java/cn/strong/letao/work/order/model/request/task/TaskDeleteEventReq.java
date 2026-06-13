package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/4/6 16:32
 */
@ApiModel("任务删除事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskDeleteEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("是否删除提醒")
    private Boolean hasDeleteRemind;

    @ApiModelProperty("是否删除延时任务")
    private Boolean hasDeleteDelayTask;

}
