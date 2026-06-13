package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.task.dao.TaskRelationDao;
import cn.strong.letao.work.task.dao.mapper.TaskRelationMapper;
import cn.strong.letao.work.task.entity.TaskRelation;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 任务关联表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Service
public class TaskRelationDaoImpl extends CustomServiceImpl<TaskRelationMapper, TaskRelation> implements TaskRelationDao {

    @Override
    public List<TaskRelation> queryByTaskId(Long taskId) {
        return this.lambdaQuery()
                .eq(TaskRelation::getTaskId, taskId)
                .list();
    }

    @Override
    public List<TaskRelation> queryByTaskIdAndRelationType(Long taskId, Integer relationType) {
        return this.lambdaQuery()
                .eq(TaskRelation::getTaskId, taskId)
                .eq(TaskRelation::getRelationType, relationType)
                .list();
    }

    @Override
    public List<TaskRelation> queryByRelationIdAndRelationType(Long relationId, Integer relationType) {
        return this.lambdaQuery()
                .eq(TaskRelation::getRelationId, relationId)
                .eq(TaskRelation::getRelationType, relationType)
                .list();
    }

    @Override
    public boolean deleteByTaskId(Long taskId, Long userId) {
        return this.lambdaUpdate()
                .eq(TaskRelation::getTaskId, taskId)
                .set(TaskRelation::getModifiedBy, userId)
                .remove();
    }

    @Override
    public boolean updateRelationIdByTaskIdAndRelationType(Long taskId, Integer relationType, Long newRelationId) {
        return this.lambdaUpdate()
                .eq(TaskRelation::getTaskId, taskId)
                .eq(TaskRelation::getRelationType, relationType)
                .set(TaskRelation::getRelationId, newRelationId)
                .update();
    }

    @Override
    public boolean deleteByTaskIdAndRelationTypes(Long taskId, List<Integer> relationTypes) {
        return this.lambdaUpdate()
                .eq(TaskRelation::getTaskId, taskId)
                .in(TaskRelation::getRelationType, relationTypes)
                .remove();
    }
}
