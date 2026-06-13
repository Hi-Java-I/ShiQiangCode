package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.dao.ScheduleRemindDao;
import cn.strong.letao.work.task.dao.mapper.ScheduleRemindMapper;
import cn.strong.letao.work.task.entity.ScheduleRemind;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 日程提醒表 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-09-17
 */
@Service
public class ScheduleRemindDaoImpl extends CustomServiceImpl<ScheduleRemindMapper, ScheduleRemind> implements ScheduleRemindDao {

    @Override
    public List<Long> getIdListByTaskId(Long taskId) {
        List<ScheduleRemind> scheduleRemindIdList = this.lambdaQuery()
                .eq(ScheduleRemind::getTaskId, taskId)
                .select(ScheduleRemind::getId)
                .list();
        return CollectionUtils.convertList(scheduleRemindIdList, ScheduleRemind::getId);
    }
}
