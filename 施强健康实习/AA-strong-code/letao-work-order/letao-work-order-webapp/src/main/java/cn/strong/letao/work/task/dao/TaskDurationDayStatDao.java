package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.model.request.task.stat.TaskDurationDayStatQueryReq;
import cn.strong.letao.work.task.entity.TaskDurationDayStat;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 乐桃任务耗时统计日表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
public interface TaskDurationDayStatDao extends IService<TaskDurationDayStat> {

    List<TaskDurationDayStat> getTaskDurationDayStatList(TaskDurationDayStatQueryReq req);
}
