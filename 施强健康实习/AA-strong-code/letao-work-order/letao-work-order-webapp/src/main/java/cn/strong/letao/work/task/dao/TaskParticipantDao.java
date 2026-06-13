package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.TaskParticipant;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 任务相关参与者表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
public interface TaskParticipantDao extends IService<TaskParticipant> {

    List<Integer> getRelationWithTask(Long taskId, Long userId);

    List<Long> getUserIdWithParticipantType(Long taskId, List<Integer> participantType);

    /**
     * 获取任务participant表角色对应用户ID
     * @param taskId
     * @param otherRoles
     * @return roleID-userID
     */
    Map<Integer, List<Long>> getParticipantUserIdsMap(Long taskId, List<Integer> otherRoles);

    Map<Integer, List<Long>> getAllParticipantUserIdsMap(Long taskId);
}
