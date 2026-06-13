package cn.strong.letao.work.task.pojo;

import cn.hutool.core.bean.BeanUtil;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.*;

/**
 * 创建任务请求对象
 * 
 * @author Mars
 * @date 2023/4/2 19:59
 */
public class TaskCreateAO extends TaskBaseAO<TaskCreateEventReq, Long> implements BaseTaskEventRequest, TaskEditEventRequest {

    public TaskCreateAO(TaskCreateEventReq request, HeaderMessage headerMessage) {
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
        req.setTaskEventEnum(TaskEventEnum.CREATE);
        req.setTaskConfig(headerMessage.getTaskConfig());
        return req;
    }

    @Override
    public TaskEditEventReq getTaskEditEventReq() {
        TaskEditEventReq req = BeanUtil.copyProperties(this.req, TaskEditEventReq.class);
        req.setTaskEventEnum(TaskEventEnum.CREATE);
        return req;
    }

}