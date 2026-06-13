package cn.strong.letao.work.task.component;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskDeleteEventReq;
import cn.strong.letao.work.task.dao.TaskRelationDao;
import cn.strong.letao.work.task.pojo.TaskCommonAO;
import cn.strong.letao.work.task.entity.TaskRelation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 任务关联删除 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskRelationDeleteComponent extends TaskBaseBusinessComponent<TaskBaseEventReq, Boolean> {

    @Resource
    private TaskRelationDao taskRelationDao;

    @Override
    public void checkParams(TaskBaseAO<TaskBaseEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskBaseEventReq, Boolean> request) {
        TaskBaseEventReq req = request.getReq();
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

        if (Objects.isNull(req.getHasDeleteRelation()) || BooleanUtil.isFalse(req.getHasDeleteRelation())) {
            return;
        }

        List<TaskRelation> taskRelationList = taskRelationDao.queryByTaskId(req.getTaskId());
        if (CollectionUtils.isEmpty(taskRelationList)) {
            return;
        }

        if (BooleanUtil.isTrue(req.getHasDeleteRelation())) {
            taskRelationDao.deleteByTaskId(req.getTaskId(), taskAuthInfo.getOperatorId());
        }

        if (BooleanUtil.isTrue(req.getHasDeleteRelationTask())) {
            List<Long> taskIds = CollectionUtils.convertList(taskRelationList, TaskRelation::getRelationId);

            TaskEventEnum taskEventEnum = TaskEventEnum.DELETE;
            taskIds.forEach(taskId -> {
                TaskDeleteEventReq taskDeleteEventReq = new TaskDeleteEventReq();
                taskDeleteEventReq.setTaskId(taskId);
                TaskBaseAO<TaskDeleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDeleteEventReq, request.getHeaderMessage(), taskEventEnum);
                TaskEventContext.<TaskDeleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
            });
        }
    }

}