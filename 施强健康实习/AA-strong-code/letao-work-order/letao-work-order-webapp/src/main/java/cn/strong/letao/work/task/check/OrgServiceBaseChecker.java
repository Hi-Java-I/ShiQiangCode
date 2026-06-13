package cn.strong.letao.work.task.check;

import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.order.model.request.task.BaseTaskEventReq;
import cn.strong.letao.work.task.pojo.BaseTaskEventRequest;
import cn.strong.letao.work.task.pojo.TaskServiceConfigPO;
import cn.strong.letao.work.task.service.ITaskServiceConfigService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class OrgServiceBaseChecker implements IBusinessComponent<BaseTaskEventRequest> {
    @Resource
    private ITaskServiceConfigService taskServiceConfigService;

    @Override
    public void execute(BaseTaskEventRequest request) {
        BaseTaskEventReq baseTaskEventReq = request.getBaseTaskEventReq();
        TaskServiceConfigPO entity = new TaskServiceConfigPO();
        entity.setOrgRootId(baseTaskEventReq.getOrgRootId());
        entity.setSystemId(baseTaskEventReq.getSystemSource());
        taskServiceConfigService.getOrSaveThisTaskServiceConfig(entity);
    }
}
