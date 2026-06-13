package cn.strong.letao.work.task.dao;

import cn.strong.letao.work.task.entity.DelayTask;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * 延时任务表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-25 21:00:16
 */
public interface DelayTaskDao extends IService<DelayTask> {

    List<Long> getIdListByTaskId(Long taskId);
}
