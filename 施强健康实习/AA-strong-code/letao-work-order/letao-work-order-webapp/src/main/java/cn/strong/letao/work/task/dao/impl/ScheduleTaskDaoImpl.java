package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.dao.mapper.ScheduleTaskMapper;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 计划任务表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-09-17
 */
@Service
public class ScheduleTaskDaoImpl extends CustomServiceImpl<ScheduleTaskMapper, ScheduleTask> implements ScheduleTaskDao {

    @Override
    public boolean updateTaskStatus(Long id, Integer taskStatus, String failMsg) {
        return this.lambdaUpdate()
                .eq(ScheduleTask::getId, id)
                .set(ScheduleTask::getTaskStatus, taskStatus)
                .set(Objects.nonNull(failMsg), ScheduleTask::getErrorInfo, failMsg)
                .update();
    }

    @Override
    public List<ScheduleTask> getByTaskStatusAndActionTimeBetween(Integer taskStatus, LocalDateTime minDateTime, LocalDateTime maxDateTime) {
        return this.lambdaQuery()
                .eq(ScheduleTask::getTaskStatus, taskStatus)
                .ge(Objects.nonNull(minDateTime), ScheduleTask::getActionTime, minDateTime)
                .le(Objects.nonNull(maxDateTime), ScheduleTask::getActionTime, maxDateTime)
                .list();
    }

    @Override
    public boolean deleteBySourceTypeAndSourceIds(Integer sourceType, List<Long> sourceIds) {
        if (CollectionUtils.isEmpty(sourceIds)) {
            return false;
        }
        return this.lambdaUpdate()
                .eq(ScheduleTask::getSourceType, sourceType)
                .in(ScheduleTask::getSourceId, sourceIds)
                .remove();
    }
}
