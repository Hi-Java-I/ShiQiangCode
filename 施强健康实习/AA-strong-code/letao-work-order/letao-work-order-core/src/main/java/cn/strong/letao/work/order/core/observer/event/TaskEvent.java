package cn.strong.letao.work.order.core.observer.event;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import lombok.Data;

/**
 * 事件参数
 *
 * @author Mars
 * @date 2023/4/6 9:44
 */
@Data
public class TaskEvent {

    private TaskEventEnum taskEventEnum;

    private Long taskId;

    private Long transferUserId;
}
