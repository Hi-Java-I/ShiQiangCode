package cn.strong.letao.work.task.component;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.RelationTaskCreateReq;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskDeleteEventReq;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.dao.TaskRelationDao;
import cn.strong.letao.work.task.pojo.TaskCommonAO;
import cn.strong.letao.work.task.entity.TaskRelation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 任务关联更新 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskRelationAddComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private TaskRelationCreateComponent taskRelationCreateComponent;

    @Resource
    private TaskRelationDao taskRelationDao;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();

        if (Objects.isNull(req.getHasDeleteRelation()) && CollectionUtils.isEmpty(req.getRelationTaskList())) {
            return;
        }

        if (BooleanUtil.isTrue(req.getHasDeleteRelation())) {
            deleteTaskRelations(request);
        }

        List<RelationTaskCreateReq> relationTaskList = req.getRelationTaskList();
        if (CollectionUtils.isEmpty(relationTaskList)) {
            return;
        }

        taskRelationCreateComponent.createRelationTask(req.getTaskId(), relationTaskList, request.getHeaderMessage());
    }

    private void deleteTaskRelations(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();
        TaskAuthInfo taskAuthInfo = request.getTaskAuthInfo();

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