package cn.strong.letao.work.task.message.handler;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.task.AppLockKeys;
import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.alert.DelayTaskHookAlertService;
import com.dtflys.forest.Forest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Objects;

/**
 * 日程提醒 处理器
 *
 * @author Mars
 * @date 2023/6/15 17:48
 */
@Component
@Slf4j
public class ScheduleRemindHandler {

    private static final Long BETWEEN_SECONDS = 120L;

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private DelayTaskHookAlertService delayTaskHookAlertService;

    /**
     * 发送日程提醒
     * @param scheduleTaskId 计划任务id
     */
    @Dlock(prefix = AppLockKeys.SCHEDULE_REMIND_LOCK, name = "#scheduleTaskId")
    public void doHandle(Long scheduleTaskId, boolean isSendNow) {
        ScheduleTask scheduleTask = scheduleTaskDao.getById(scheduleTaskId);
        if (Objects.isNull(scheduleTask)) {
            log.warn("ScheduleRemindHandler日程提醒不存在，scheduleTaskId={}", scheduleTaskId);
            return;
        }

        if (!isCanSend(scheduleTask)) {
            log.warn("ScheduleRemindHandler日程提醒不可发送，scheduleTaskId={}, taskStatus={}", scheduleTaskId, scheduleTask.getTaskStatus());
            return;
        }

        if (!isSendNow) {
            LocalDateTime sendTime = scheduleTask.getActionTime();
            long betweenSeconds = LocalDateTimeUtil.between(sendTime, LocalDateTime.now(), ChronoUnit.SECONDS);
            if (Math.abs(betweenSeconds) > BETWEEN_SECONDS) {
                log.warn("ScheduleRemindHandler发送时间有误，scheduleTaskId={}, sendTime={}, nowTime={}, betweenSeconds={}", scheduleTaskId, sendTime, LocalDateTime.now(), betweenSeconds);
                scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.EXCEPTION.getCode(), "发送时间有误");
                return;
            }
        }

        try {
            doAction(scheduleTask);
        } catch (Exception e) {
            scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.EXCEPTION.getCode(), e.getMessage());
        }

    }

    private void doAction(ScheduleTask scheduleTask) {
        // http回调处理
        String callbackUrl = scheduleTask.getCallbackUrl();
        String headerParams = scheduleTask.getHeaderParams();
        String bodyParams = scheduleTask.getBodyParams();

        Map<String, Object> headerMap = JsonUtils.parse(headerParams);

        Long scheduleTaskId = scheduleTask.getId();
        try {
            Result<?> result = Forest.post(callbackUrl)
                    .backend("okhttp3")
                    .addHeader(headerMap)
                    .contentTypeJson()
                    .addBody(bodyParams)
                    .execute(Result.class);
            if (BooleanUtil.isTrue(result.getSuccess())) {
                scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.SUCCESS.getCode(), null);
            } else {
                scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.FAIL.getCode(), result.toString());
                // 企微告警通知
                String message = MessageFormat.format("ScheduleRemindHandler#doAction调用失败, scheduleTaskId={0}", scheduleTaskId);
                delayTaskHookAlertService.send(message, JsonUtils.toJSONString(result));
            }
        } catch (Exception e) {
            log.error("ScheduleRemindHandler#doAction调用异常, msg={}, scheduleTaskId={}", e.getMessage(), scheduleTaskId);
            scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.CALL_BACK_EXCEPTION.getCode(), e.getMessage());
            // 企微告警通知
            String message = MessageFormat.format("ScheduleRemindHandler#doAction调用异常, scheduleTaskId={0}", scheduleTaskId);
            delayTaskHookAlertService.send(message, ExceptionUtils.getStackTrace(e));
        }
    }

    private boolean isCanSend(ScheduleTask scheduleTask) {
        Integer taskStatus = scheduleTask.getTaskStatus();
        return !ScheduleTaskStatusEnum.SUCCESS.getCode().equals(taskStatus);
    }

}


