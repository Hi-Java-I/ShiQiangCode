package cn.strong.letao.work.task.dao;

import cn.strong.common.base.Page;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.task.pojo.TaskTree;

/**
 * @author szz
 * @date 2023/4/27 11:40
 */
public interface TaskDao {
    Page<TaskTree> getTaskListCondition(TaskQueryRequest req, TaskAuthInfo taskAuthInfo);
}
