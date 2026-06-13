package cn.strong.letao.work.task.component;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.RelationTaskUpdateReq;
import cn.strong.letao.work.order.model.request.task.TaskUpdateEventReq;
import cn.strong.letao.work.task.dao.TaskRelationDao;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 任务关联更新 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class TaskRelationUpdateComponent extends TaskBaseBusinessComponent<TaskUpdateEventReq, Boolean> {

    @Resource
    private TaskRelationDao taskRelationDao;

    @Override
    public void execute(TaskBaseAO<TaskUpdateEventReq, Boolean> request) {
        TaskUpdateEventReq req = request.getReq();

        List<RelationTaskUpdateReq> updateRelationTaskList = req.getUpdateRelationTaskList();

        if (CollectionUtils.isEmpty(updateRelationTaskList)) {
            return;
        }

        for (RelationTaskUpdateReq relationTaskUpdateReq : updateRelationTaskList) {
            if (ObjectUtils.anyNull(relationTaskUpdateReq.getRelationType(), relationTaskUpdateReq.getNewRelationId())) {
                continue;
            }
            taskRelationDao.updateRelationIdByTaskIdAndRelationType(req.getTaskId(), relationTaskUpdateReq.getRelationType(), relationTaskUpdateReq.getNewRelationId());
        }
    }

}