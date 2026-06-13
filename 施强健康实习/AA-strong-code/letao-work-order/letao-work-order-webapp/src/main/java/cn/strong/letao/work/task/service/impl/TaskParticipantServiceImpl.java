package cn.strong.letao.work.task.service.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.dao.mapper.TaskParticipantMapper;
import cn.strong.letao.work.task.entity.TaskParticipant;
import cn.strong.letao.work.task.service.TaskParticipantService;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 任务相关参与者表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Service
public class TaskParticipantServiceImpl extends CustomServiceImpl<TaskParticipantMapper, TaskParticipant> implements TaskParticipantService {

    @Override
    public List<Long> getParticipantIdsByTaskIdAndParticipantType(Long taskId, Integer participantType) {
        List<TaskParticipant> taskParticipants = this.lambdaQuery()
                .select(TaskParticipant::getParticipantId)
                .eq(TaskParticipant::getTaskId, taskId)
                .eq(Objects.nonNull(participantType), TaskParticipant::getParticipantType, participantType)
                .list();
        return CollectionUtils.convertToList(taskParticipants, TaskParticipant::getParticipantId);
    }

    @Override
    public void removeByTaskIdAndParticipantIdsInAndParticipantType(Long taskId, Collection<Long> participantIds, Integer participantType) {
        LambdaQueryWrapper<TaskParticipant> wrapper = Wrappers.<TaskParticipant>lambdaQuery()
                .eq(TaskParticipant::getTaskId, taskId)
                .eq(TaskParticipant::getParticipantType, participantType)
                .in(TaskParticipant::getParticipantId, participantIds);
        this.remove(wrapper);
    }

    @Override
    public List<TaskParticipant> getParticipantIds(List<Long> taskIds) {
        LambdaQueryWrapper<TaskParticipant> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(TaskParticipant::getTaskId,taskIds);
        return this.getBaseMapper().selectList(wrapper);
    }
}
