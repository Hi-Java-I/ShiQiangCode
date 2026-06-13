package cn.strong.letao.work.task.pojo;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.*;

/**
 * 修改任务请求对象
 * 
 * @author Mars
 * @date 2023/4/2 19:59
 */
public class TaskUpdateAO extends TaskBaseAO<TaskUpdateEventReq, Boolean> implements BaseTaskEventRequest, TaskEditEventRequest {

    public TaskUpdateAO(TaskUpdateEventReq request, HeaderMessage headerMessage) {
        super(request, headerMessage);
    }

    @Override
    public BaseTaskEventReq getBaseTaskEventReq() {
        HeaderMessage headerMessage = getHeaderMessage();
        TaskAuthInfo taskAuthInfo = headerMessage.getTaskAuthInfo();

        BaseTaskEventReq req = new BaseTaskEventReq();
        req.setUserId(taskAuthInfo.getOperatorId());
        req.setOrgRootId(taskAuthInfo.getOrgRootId());
        req.setSystemSource(taskAuthInfo.getSystemId());
        req.setTaskEventEnum(TaskEventEnum.UPDATE);
        req.setTaskId(getReq().getTaskId());
        req.setTaskConfig(headerMessage.getTaskConfig());
        return req;
    }

    @Override
    public TaskEditEventReq getTaskEditEventReq() {
        TaskEditEventReq req = BeanUtil.copyProperties(this.req, TaskEditEventReq.class);
        req.setTaskEventEnum(TaskEventEnum.UPDATE);
        return req;
    }

    @Override
    public Long getTaskId() {
        TaskUpdateEventReq req = getReq();
        return req.getTaskId();
    }
}