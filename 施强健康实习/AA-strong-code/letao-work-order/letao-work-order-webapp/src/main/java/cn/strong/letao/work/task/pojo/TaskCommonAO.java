package cn.strong.letao.work.task.pojo;

import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.BaseTaskEventReq;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;

/**
 * 任务业务公共AO对象
 *
 * @author Mars
 * @date 2023/4/2 19:59
 */
public class TaskCommonAO<R extends TaskBaseEventReq, T> extends TaskBaseAO<R, T> implements BaseTaskEventRequest {

    private final TaskEventEnum taskEventEnum;

    public TaskCommonAO(R req, HeaderMessage headerMessage, TaskEventEnum taskEventEnum) {
        super(req, headerMessage);
        this.taskEventEnum = taskEventEnum;
    }

    @Override
    public BaseTaskEventReq getBaseTaskEventReq() {
        HeaderMessage headerMessage = getHeaderMessage();
        TaskAuthInfo taskAuthInfo = headerMessage.getTaskAuthInfo();

        BaseTaskEventReq req = new BaseTaskEventReq();
        req.setUserId(taskAuthInfo.getOperatorId());
        req.setOrgRootId(taskAuthInfo.getOrgRootId());
        req.setSystemSource(taskAuthInfo.getSystemId());

        TaskBaseEventReq eventReq = getReq();
        req.setTaskId(eventReq.getTaskId());
        req.setTaskEventEnum(taskEventEnum);
        req.setTaskConfig(headerMessage.getTaskConfig());

        return req;
    }

}