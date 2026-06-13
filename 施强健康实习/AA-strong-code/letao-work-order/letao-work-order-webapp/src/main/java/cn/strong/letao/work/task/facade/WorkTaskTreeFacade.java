package cn.strong.letao.work.task.facade;

import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskQueryRequest;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.pojo.TaskTree;
import cn.strong.letao.work.task.utils.TaskTreeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @ClassName: WorkTaskTreeFacade
 * @Description:
 * @Author: yaofeng
 * @create: 2023-04-03 14:59
 **/
@Component
@Slf4j
public class WorkTaskTreeFacade {

    @Autowired
    private TaskInfoDao taskInfoDao;

    public List<TaskTree> getTaskChildrenTree(Long taskId, TaskAuthInfo auth) {
        if (Objects.isNull(auth)) {
            throw new ParamValiateException("参数异常");
        }
        List<TaskInfo> root = taskInfoDao.getByIds(Arrays.asList(taskId));
        if (CollectionUtils.isEmpty(root)) {
            log.error("未查询到树根节点数据={}", taskId);
            return null;
        }
        TaskInfo parent = root.get(0);
        List<TaskTree> list = taskInfoDao.queryRecursionChildrenByParentId(taskId, auth.getOrgRootId());
        if (CollectionUtils.isEmpty(list)){
            return new ArrayList<>();
        }
        return TaskTreeUtil.buildTree(list, parent.getId());
    }


    public com.baomidou.mybatisplus.extension.plugins.pagination.Page<TaskTree> getTaskChildrenByParentId(TaskQueryRequest req, TaskAuthInfo auth) {
        if (Objects.isNull(auth)) {
            throw new ParamValiateException("参数异常");
        }
        return taskInfoDao.queryChildrenByParentId(req,auth.getOrgRootId());
    }

}
