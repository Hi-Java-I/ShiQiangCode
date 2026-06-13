package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.ScheduleTask;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 计划任务表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
public interface ScheduleTaskDao extends IService<ScheduleTask> {

    boolean updateTaskStatus(Long id, Integer taskStatus, String failMsg);

    List<ScheduleTask> getByTaskStatusAndActionTimeBetween(Integer taskStatus, LocalDateTime minDateTime, LocalDateTime maxDateTime);

    boolean deleteBySourceTypeAndSourceIds(Integer sourceType, List<Long> sourceIds);
}
