package cn.strong.letao.work.task.dao.impl;

import cn.strong.leke.common.utils.CollectionUtils;
import cn.strong.letao.work.task.dao.TaskParticipantDao;
import cn.strong.letao.work.task.dao.mapper.TaskParticipantMapper;
import cn.strong.letao.work.task.entity.TaskParticipant;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 任务相关参与者表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-03-31
 */
@Service
public class TaskParticipantDaoImpl extends CustomServiceImpl<TaskParticipantMapper, TaskParticipant> implements TaskParticipantDao {
    @Resource
    private TaskParticipantMapper taskParticipantMapper;

    @Override
    public List<Integer> getRelationWithTask(Long taskId, Long userId) {
        QueryWrapper<TaskParticipant> qw = new QueryWrapper<>();
        qw.select("participant_type");
        qw.eq("task_id", taskId);
        qw.eq("participant_id", userId);
        List<TaskParticipant> taskParticipants = taskParticipantMapper.selectList(qw);
        if (CollectionUtils.isEmpty(taskParticipants)) {
            return new ArrayList<>();
        } else {
            return taskParticipants.stream().map(TaskParticipant::getParticipantType).collect(Collectors.toList());
        }
    }

    @Override
    public List<Long> getUserIdWithParticipantType(Long taskId, List<Integer> participantTypes) {
        QueryWrapper<TaskParticipant> qw = new QueryWrapper<>();
        qw.select("participant_id");
        qw.eq("task_id",taskId);
        qw.in("participant_type",participantTypes);
        return taskParticipantMapper.selectList(qw).stream().map(TaskParticipant::getParticipantId).collect(Collectors.toList());
    }

    @Override
    public Map<Integer, List<Long>> getParticipantUserIdsMap(Long taskId, List<Integer> participantTypes) {
        QueryWrapper<TaskParticipant> qw = new QueryWrapper<>();
        qw.select("participant_id","participant_type");
        qw.eq("task_id", taskId);
        if (CollectionUtils.isNotEmpty(participantTypes)) {
            qw.in("participant_type", participantTypes);
        }
        Map<Integer, List<TaskParticipant>> map = taskParticipantMapper.selectList(qw).stream().collect(Collectors.groupingBy(TaskParticipant::getParticipantType));
        Map<Integer, List<Long>> resultMap = new HashMap<>();
        for (Integer key : map.keySet()) {
            List<Long> userIds = map.get(key).stream().map(TaskParticipant::getParticipantId).collect(Collectors.toList());
            resultMap.put(key, userIds);
        }
        return resultMap;
    }

    @Override
    public Map<Integer, List<Long>> getAllParticipantUserIdsMap(Long taskId) {
        return this.getParticipantUserIdsMap(taskId,new ArrayList<>());
    }
}
