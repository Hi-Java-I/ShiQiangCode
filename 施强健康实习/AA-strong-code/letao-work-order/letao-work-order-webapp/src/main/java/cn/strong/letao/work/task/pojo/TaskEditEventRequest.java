package cn.strong.letao.work.task.pojo;

import cn.strong.letao.work.order.model.request.task.TaskEditEventReq;

/**
 * 任务事件基本请求参数
 * 
 * @author Mars
 * @date 2023/4/2 23:45
 */
public interface TaskEditEventRequest {

    TaskEditEventReq getTaskEditEventReq();

    default Long getTaskId() {
        return null;
    }

}