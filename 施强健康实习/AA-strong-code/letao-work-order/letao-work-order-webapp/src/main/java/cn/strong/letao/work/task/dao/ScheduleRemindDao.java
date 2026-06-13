package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.ScheduleRemind;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 日程提醒表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
public interface ScheduleRemindDao extends IService<ScheduleRemind> {

    List<Long> getIdListByTaskId(Long taskId);
}
