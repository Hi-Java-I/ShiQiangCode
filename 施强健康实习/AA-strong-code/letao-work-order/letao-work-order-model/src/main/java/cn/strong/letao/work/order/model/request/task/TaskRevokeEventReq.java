package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/4/6 16:32
 */
@ApiModel("任务撤回事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskRevokeEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

}
