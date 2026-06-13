package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.dao.DelayTaskDao;
import cn.strong.letao.work.task.dao.mapper.DelayTaskMapper;
import cn.strong.letao.work.task.entity.DelayTask;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 延时任务表 服务实现类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-25 21:00:16
 */
@Service
public class DelayTaskDaoImpl extends CustomServiceImpl<DelayTaskMapper, DelayTask> implements DelayTaskDao {

    @Override
    public List<Long> getIdListByTaskId(Long taskId) {
        List<DelayTask> delayTaskIdList = this.lambdaQuery()
                .eq(DelayTask::getTaskId, taskId)
                .select(DelayTask::getId)
                .list();
        return CollectionUtils.convertList(delayTaskIdList, DelayTask::getId);
    }
}
