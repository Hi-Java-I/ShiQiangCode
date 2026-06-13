package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 任务超时事件
 * @author szz
 * @date 2023/4/12 9:57
 */
@ApiModel("任务超时事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskTimeoutEventReq extends TaskBaseEventReq{
    private static final long serialVersionUID = 1L;

}
