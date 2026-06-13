package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.order.model.request.task.stat.TaskDurationDayStatQueryReq;
import cn.strong.letao.work.task.dao.TaskDurationDayStatDao;
import cn.strong.letao.work.task.dao.mapper.TaskDurationDayStatMapper;
import cn.strong.letao.work.task.entity.TaskDurationDayStat;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 乐桃任务耗时统计日表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
@Service
public class TaskDurationDayStatDaoImpl extends CustomServiceImpl<TaskDurationDayStatMapper, TaskDurationDayStat> implements TaskDurationDayStatDao {

    @Override
    public List<TaskDurationDayStat> getTaskDurationDayStatList(TaskDurationDayStatQueryReq req) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(req.getSystemId()), TaskDurationDayStat::getSystemId, req.getSystemId())
                .eq(Objects.nonNull(req.getTenantId()), TaskDurationDayStat::getTenantId, req.getTenantId())
                .ge(Objects.nonNull(req.getStatDateFrom()), TaskDurationDayStat::getStatDate, req.getStatDateFrom())
                .le(Objects.nonNull(req.getStatDateTo()), TaskDurationDayStat::getStatDate, req.getStatDateTo())
                .list();
    }
}
