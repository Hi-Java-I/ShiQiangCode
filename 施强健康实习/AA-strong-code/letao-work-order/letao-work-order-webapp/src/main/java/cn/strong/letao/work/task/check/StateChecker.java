package cn.strong.letao.work.task.check;

import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.task.pojo.BaseTaskEventRequest;
import cn.strong.letao.work.task.service.IStateCheckConfigService;
import cn.strong.letao.work.task.service.ITaskService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class StateChecker implements IBusinessComponent<BaseTaskEventRequest> {

    @Resource
    private ITaskService taskService;

    @Resource
    private IStateCheckConfigService stateCheckConfigService;

    @Override
    public void execute(BaseTaskEventRequest request) {

        /**
        BaseTaskEventReq req = request.getBaseTaskEventReq();
        if(Objects.equals(req.getTaskEventEnum(), TaskEventEnum.CREATE)) {
            return;
        }
        Task taskInfo = taskService.getTaskInfoById(req.getTaskId());
        Integer state = taskInfo.getWorkorderInfo().getState();
        Asserts.isTrue(stateCheckConfigService.isAllow(req.getTaskEventEnum(),state, req.getSystemSource(), req.getTaskConfig().getTaskCheckConfigType()),"非当前状态允许操作");
        */
    }
}
