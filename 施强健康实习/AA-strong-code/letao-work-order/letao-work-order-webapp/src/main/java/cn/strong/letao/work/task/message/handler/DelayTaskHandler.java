package cn.strong.letao.work.task.message.handler;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Result;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.task.AppLockKeys;
import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.alert.DelayTaskHookAlertService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.dtflys.forest.Forest;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 延时任务 处理器
 *
 * @author Mars
 * @date 2023/6/15 17:48
 */
@Component
@Slf4j
public class DelayTaskHandler {

    private static final Long BETWEEN_SECONDS = 120L;
    private static final int CALL_BACK_BATCH_SIZE = 100;
    private static final String LOCAL_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private DelayTaskHookAlertService delayTaskHookAlertService;

    /**
     * 发送延时任务提醒
     * @param scheduleTaskId 计划任务id
     */
    @Dlock(prefix = AppLockKeys.DELAY_TASK_LOCK, name = "#scheduleTaskId")
    public void doHandle(Long scheduleTaskId, boolean isSendNow) {
        ScheduleTask scheduleTask = scheduleTaskDao.getById(scheduleTaskId);
        if (Objects.isNull(scheduleTask)) {
            log.warn("DelayTaskHandler延时任务不存在，scheduleTaskId={}", scheduleTaskId);
            return;
        }

        if (!isCanSend(scheduleTask)) {
            log.warn("DelayTaskHandler延时任务不可发送，scheduleTaskId={}, taskStatus={}", scheduleTaskId, scheduleTask.getTaskStatus());
            return;
        }

        if (!isSendNow) {
            LocalDateTime sendTime = scheduleTask.getActionTime();
            long betweenSeconds = LocalDateTimeUtil.between(sendTime, LocalDateTime.now(), ChronoUnit.SECONDS);
            if (Math.abs(betweenSeconds) > BETWEEN_SECONDS) {
                log.warn("DelayTaskHandler发送时间有误，scheduleTaskId={}, sendTime={}, nowTime={}, betweenSeconds={}", scheduleTaskId, sendTime, LocalDateTime.now(), betweenSeconds);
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

        List<TaskCreateEventReq> bodyParamList = JsonUtils.parseList(bodyParams, TaskCreateEventReq.class);
        List<List<TaskCreateEventReq>> bodyParamListParts = Lists.partition(bodyParamList, CALL_BACK_BATCH_SIZE);
        int size = bodyParamListParts.size();
        for (int i = 0; i < size; i++) {
            List<TaskCreateEventReq> bodyParamListPart = bodyParamListParts.get(i);
            try {
                String body = JSON.toJSONStringWithDateFormat(bodyParamListPart, LOCAL_DATE_TIME_FORMAT, SerializerFeature.WriteDateUseDateFormat);
                Result<?> result = Forest.post(callbackUrl)
                        .backend("okhttp3")
                        .connectTimeout(60000)
                        .readTimeout(60000)
                        .addHeader(headerMap)
                        .contentTypeJson()
                        .addBody(body)
                        .execute(Result.class);
                if (BooleanUtil.isTrue(result.getSuccess())) {
                    log.info("DelayTaskHandler#doAction调用成功, scheduleTaskId={}, i={}, size={}", scheduleTaskId, i, size);
                } else {
                    log.error("DelayTaskHandler#doAction调用失败, scheduleTaskId={}, body={}, i={}, size={}", scheduleTaskId, body, i, size);
                    scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.FAIL.getCode(), result.toString());
                    // 企微告警通知
                    String message = MessageFormat.format("DelayTaskHandler#doAction调用失败, scheduleTaskId={0}, result={1}, i={2}, size={3}", scheduleTaskId, result, i, size);
                    delayTaskHookAlertService.send(message, body);
                    return;
                }
            } catch (Exception e) {
                log.error("DelayTaskHandler#doAction调用异常, msg={}, scheduleTaskId={}, i={}, size={}", e.getMessage(), scheduleTaskId, i, size);
                scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.CALL_BACK_EXCEPTION.getCode(), e.getMessage());
                // 企微告警通知
                String message = MessageFormat.format("DelayTaskHandler#doAction调用异常, scheduleTaskId={0}, i={1}, size={2}", scheduleTaskId, i, size);
                delayTaskHookAlertService.send(message, ExceptionUtils.getStackTrace(e));
                return;
            }
        }

        scheduleTaskDao.updateTaskStatus(scheduleTaskId, ScheduleTaskStatusEnum.SUCCESS.getCode(), null);
        doHook(scheduleTask.getHookUrl(), scheduleTaskId);
    }

    private void doHook(String hookUrl, Long scheduleTaskId) {
        if (StringUtils.isBlank(hookUrl)) {
            return;
        }
        try {
            String hookResult = Forest.post(hookUrl)
                    .backend("okhttp3")
                    .connectTimeout(10000)
                    .readTimeout(10000)
                    .maxRetryCount(2)
                    .executeAsString();
            if (StringUtils.equals(hookResult, "SUCCESS")) {
                log.info("钩子回调成功, hookUrl={}, scheduleTaskId={}", hookUrl, scheduleTaskId);
            } else {
                log.warn("钩子回调失败, hookUrl={}, scheduleTaskId={}, hookResult={}", hookUrl, scheduleTaskId, hookResult);
                // 企微告警通知
                delayTaskHookAlertService.send(hookResult, null);
            }
        } catch (Exception e) {
            log.error("钩子回调异常, hookUrl={}, scheduleTaskId={}", hookUrl, scheduleTaskId, e);
            // 企微告警通知
            String message = MessageFormat.format("{0}回调异常, scheduleTaskId={1}", hookUrl, scheduleTaskId);
            delayTaskHookAlertService.send(message, ExceptionUtils.getStackTrace(e));
        }
    }

    private boolean isCanSend(ScheduleTask scheduleTask) {
        Integer taskStatus = scheduleTask.getTaskStatus();
        return !ScheduleTaskStatusEnum.SUCCESS.getCode().equals(taskStatus);
    }

}


