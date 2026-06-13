package cn.strong.letao.work.task.check;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.order.constants.task.TaskErrorMsg;
import cn.strong.letao.work.order.constants.task.TaskEventEnum;
import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskEditEventReq;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.pojo.TaskEditEventRequest;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MAX_LOCAL_DATE_TIME;
import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * 任务编辑（包括创建和修改）参数校验
 * 
 * @author Mars
 * @date 2023/4/2 23:46
 */
@Component
public class TaskEditParamCheck implements IBusinessComponent<TaskEditEventRequest> {

    @Resource
    private TaskInfoDao taskInfoDao;

    @Override
    public void execute(TaskEditEventRequest request) {
        Asserts.notNull(request, "请求不能为空");
        TaskEditEventReq req = request.getTaskEditEventReq();
        Asserts.notNull(req, "请求不能为空");

        // 任务开始时间和超时时间合理性校验
        checkStartTimeAndTimeout(req, request.getTaskId());
    }

    public void checkStartTimeAndTimeout(TaskEditEventReq req, Long taskId) {
        LocalDateTime startTime = Objects.equals(req.getStartTime(), MIN_LOCAL_DATE_TIME) ? null : req.getStartTime();
        LocalDateTime timeoutTime = Objects.equals(req.getTimeoutTime(), MAX_LOCAL_DATE_TIME) ? null : req.getTimeoutTime();

        if (Objects.nonNull(timeoutTime)) {
            if (Objects.nonNull(startTime) && !startTime.isBefore(timeoutTime)) {
                throw new ParamValiateException("任务开始时间需早于结束时间");
            }

            if (ignoreCheckTimeoutTime(req, taskId)) {
                return;
            }

            if (timeoutTime.isBefore(LocalDateTime.now())) {
                throw new ParamValiateException("任务结束时间不能小于当前时间");
            }
        }
    }

    private boolean ignoreCheckTimeoutTime(TaskEditEventReq req, Long taskId) {
        if (BooleanUtil.isTrue(req.getIgnoreTimeoutTimeCheck())) {
            return true;
        }
        if (Objects.equals(req.getTaskEventEnum(), TaskEventEnum.UPDATE)) {
            TaskInfo dbTaskInfo = taskInfoDao.getById(taskId);
            Asserts.notNull(dbTaskInfo, TaskErrorMsg.TASK_NOT_EXIST);

            return Objects.equals(dbTaskInfo.getTimeoutTime(), req.getTimeoutTime());
        }
        return false;
    }

}

