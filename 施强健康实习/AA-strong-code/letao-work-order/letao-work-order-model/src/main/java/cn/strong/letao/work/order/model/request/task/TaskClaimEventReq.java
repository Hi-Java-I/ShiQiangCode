package cn.strong.letao.work.order.model.request.task;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author Mars
 * @date 2023/4/6 16:30
 */
@ApiModel("任务认领事件请求")
@EqualsAndHashCode(callSuper = true)
@Data
public class TaskClaimEventReq extends TaskBaseEventReq {
    private static final long serialVersionUID = 1L;

}
