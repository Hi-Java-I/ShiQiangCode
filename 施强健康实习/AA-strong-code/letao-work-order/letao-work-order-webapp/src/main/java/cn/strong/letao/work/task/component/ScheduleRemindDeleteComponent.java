package cn.strong.letao.work.task.component;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.request.task.TaskDeleteEventReq;
import cn.strong.letao.work.task.service.IScheduleRemindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 日程提醒删除 核心业务组件
 *
 * @author Mars
 * @date 2023/3/29 20:20
 */
@Component
@Slf4j
public class ScheduleRemindDeleteComponent extends TaskBaseBusinessComponent<TaskDeleteEventReq, Boolean> {

    @Resource
    private IScheduleRemindService scheduleRemindService;

    @Override
    public void checkParams(TaskBaseAO<TaskDeleteEventReq, Boolean> request) {
        Asserts.notNull(request);
        Asserts.notNull(request.getReq(), "请求不能为空");
        Asserts.notNull(request.getReq().getTaskId(), "任务id不能为空");
    }

    @Override
    public void execute(TaskBaseAO<TaskDeleteEventReq, Boolean> request) {
        TaskDeleteEventReq req = request.getReq();

        if (Objects.isNull(req.getHasDeleteRemind()) || BooleanUtil.isFalse(req.getHasDeleteRemind())) {
            return;
        }

        scheduleRemindService.deleteScheduleRemindsByTaskId(req.getTaskId());
    }

}