package cn.strong.letao.work.task.service;

import cn.strong.letao.work.task.entity.TaskParticipant;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Collection;
import java.util.List;

/**
 * <p>
 * 任务相关参与者表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
public interface TaskParticipantService extends IService<TaskParticipant> {

    /**
     * 根据任务ID和参与者类型获取对应的参与者ID列表
     * @param taskId 任务ID
     * @param participantType 参与者类型
     * @param taskAuthInfo
     * @return
     */
    List<Long> getParticipantIdsByTaskIdAndParticipantType(Long taskId, Integer participantType);

    /**
     * 删除任务关联的指定类型的参与者记录
     * @param taskId 任务ID
     * @param participantIds 参与者ID列表
     * @param participantType 参与者类型
     */
    void removeByTaskIdAndParticipantIdsInAndParticipantType(Long taskId, Collection<Long> participantIds, Integer participantType);
    List<TaskParticipant> getParticipantIds(List<Long> taskIds);
}
