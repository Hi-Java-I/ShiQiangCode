package cn.strong.letao.work.task.dao.impl;

import cn.strong.letao.work.order.model.request.task.stat.TaskDayStatQueryReq;
import cn.strong.letao.work.task.dao.TaskDayStatDao;
import cn.strong.letao.work.task.dao.mapper.TaskDayStatMapper;
import cn.strong.letao.work.task.entity.TaskDayStat;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 乐桃任务统计日表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-05-12
 */
@Service
public class TaskDayStatDaoImpl extends CustomServiceImpl<TaskDayStatMapper, TaskDayStat> implements TaskDayStatDao {

    @Override
    public List<TaskDayStat> getTaskDayStatList(TaskDayStatQueryReq req) {
        return this.lambdaQuery()
                .eq(Objects.nonNull(req.getSystemId()), TaskDayStat::getSystemId, req.getSystemId())
                .eq(Objects.nonNull(req.getTenantId()), TaskDayStat::getTenantId, req.getTenantId())
                .ge(Objects.nonNull(req.getStatDateFrom()), TaskDayStat::getStatDate, req.getStatDateFrom())
                .le(Objects.nonNull(req.getStatDateTo()), TaskDayStat::getStatDate, req.getStatDateTo())
                .list();
    }
}
