package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.order.model.request.task.stat.TaskDayStatQueryReq;
import cn.strong.letao.work.task.entity.TaskDayStat;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 乐桃任务统计日表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
public interface TaskDayStatDao extends IService<TaskDayStat> {

    List<TaskDayStat> getTaskDayStatList(TaskDayStatQueryReq req);

}
