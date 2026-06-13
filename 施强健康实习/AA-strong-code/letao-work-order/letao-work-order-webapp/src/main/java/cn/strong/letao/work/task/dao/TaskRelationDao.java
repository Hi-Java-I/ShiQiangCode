package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.TaskRelation;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 任务关联表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
public interface TaskRelationDao extends IService<TaskRelation> {

    List<TaskRelation> queryByTaskId(Long taskId);

    List<TaskRelation> queryByTaskIdAndRelationType(Long taskId, Integer relationType);

    List<TaskRelation> queryByRelationIdAndRelationType(Long relationId, Integer relationType);

    boolean deleteByTaskId(Long taskId, Long userId);

    boolean updateRelationIdByTaskIdAndRelationType(Long taskId, Integer relationType, Long newRelationId);

    boolean deleteByTaskIdAndRelationTypes(Long taskId, List<Integer> relationTypes);

}
