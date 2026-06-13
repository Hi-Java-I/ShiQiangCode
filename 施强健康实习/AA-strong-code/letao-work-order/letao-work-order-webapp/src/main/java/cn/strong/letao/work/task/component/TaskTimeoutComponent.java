package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.engine.component.ITaskBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskTimeoutEventReq;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.facade.TaskFacade;
import cn.strong.letao.work.task.utils.GlobalCommonUtils;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

@Component
public class TaskTimeoutComponent implements ITaskBusinessComponent<TaskTimeoutEventReq, Boolean> {
    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public void checkParams(TaskBaseAO<TaskTimeoutEventReq, Boolean> request) {
        Long taskId = request.getReq().getTaskId();
        if(Objects.isNull(taskId)) {
            request.setResult(false);
            return;
        }
        TaskInfo taskInfo = taskInfoDao.getById(taskId);
        Integer state = taskInfo.getState();
        if(Objects.equals(state, WorkOrderState.REVOKE.getCode()) || Objects.equals(state,WorkOrderState.FINISHED.getCode())) {
            request.setResult(false);
        }
    }

    @Override
    public void execute(TaskBaseAO<TaskTimeoutEventReq, Boolean> request) {
        List<Long> overdueTaskIds = taskInfoDao.queryTaskOverdueList();
        if (CollectionUtils.isEmpty(overdueTaskIds)) {
            return;
        }

        String subStateJson = GlobalCommonUtils.getSubStateJson(SecondStateEnum.EXPIRED.getCode());
        List<List<Long>> overdueTaskIdListPart = Lists.partition(overdueTaskIds, 10);
        overdueTaskIdListPart.forEach(overdueTaskIdList ->
            taskInfoDao.lambdaUpdate()
                    .set(TaskInfo::getSubState, subStateJson)
                    .in(TaskInfo::getId, overdueTaskIdList)
                    .update()
        );
    }
}
