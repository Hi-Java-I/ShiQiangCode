package cn.strong.letao.work.task.dao.impl;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.task.dao.TaskDao;
import cn.strong.letao.work.task.dao.mapper.TaskMapper;
import cn.strong.letao.work.task.pojo.TaskTree;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * <p>
 * 任务 数据库操作封装实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2023-04-13
 */
@Service
public class TaskDaoImpl implements TaskDao {

    @Resource
    private TaskMapper taskMapper;

    @Override
    public Page<TaskTree> getTaskListCondition(TaskQueryRequest req, TaskAuthInfo taskAuthInfo) {
        return null;
    }
}
