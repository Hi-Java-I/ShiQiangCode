package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.HeaderMessage;
import cn.strong.letao.work.order.model.request.task.RelationTaskCreateReq;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.dao.TaskRelationDao;
import cn.strong.letao.work.task.pojo.TaskCreateAO;
import cn.strong.letao.work.task.entity.TaskRelation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 任务关联任务创建 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskRelationCreateComponent extends TaskBaseBusinessComponent<TaskCreateEventReq, Long> {

    @Resource
    private TaskRelationDao taskRelationDao;

    @Override
    public void execute(TaskBaseAO<TaskCreateEventReq, Long> request) {
        Long mainTaskId = request.getResult();

        TaskCreateEventReq req = request.getReq();
        HeaderMessage headerMessage = request.getHeaderMessage();

        // 关联任务创建
        createRelationTask(mainTaskId, req.getRelationTaskList(), headerMessage);
    }

    public void createRelationTask(Long mainTaskId, List<RelationTaskCreateReq> relationTaskList, HeaderMessage headerMessage) {
        if (CollectionUtils.isEmpty(relationTaskList)) {
            return;
        }

        List<TaskRelation> taskRelationList = Lists.newArrayList();

        Long userId = headerMessage.getTaskAuthInfo().getOperatorId();
        for (RelationTaskCreateReq relationTaskCreateReq : relationTaskList) {
            Long relationTaskId = getRelationId(headerMessage, relationTaskCreateReq);

            TaskRelation taskRelation = new TaskRelation();
            taskRelation.setTaskId(mainTaskId);
            taskRelation.setRelationType(relationTaskCreateReq.getRelationType());
            taskRelation.setRelationId(relationTaskId);
            taskRelation.setCreatedBy(userId);
            taskRelation.setModifiedBy(userId);
            taskRelationList.add(taskRelation);
        }

        if (CollectionUtils.isNotEmpty(taskRelationList)) {
            taskRelationDao.saveBatch(taskRelationList);
        }
    }

    private Long getRelationId(HeaderMessage headerMessage, RelationTaskCreateReq relationTaskCreateReq) {
        if (Objects.nonNull(relationTaskCreateReq.getRelationId())) {
            return relationTaskCreateReq.getRelationId();
        }
        TaskCreateEventReq taskCreateEventReq = relationTaskCreateReq.getTaskCreateEventReq();

        TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(taskCreateEventReq, headerMessage);
        return TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
    }

}