package cn.strong.letao.work.task.component;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.order.constants.task.TaskLockKeys;
import cn.strong.letao.work.order.core.engine.component.IBusinessComponent;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskBaseEventReq;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.facade.TaskQueryFacade;
import cn.strong.letao.work.task.service.alert.DelayTaskHookAlertService;
import cn.strong.letao.work.task.utils.TaskUtil;
import cn.strong.spring.transaction.PostActionTransactionSynchronizationHandler;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.dtflys.forest.Forest;
import com.dtflys.forest.backend.okhttp3.OkHttp3Backend;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * @author Mars
 * @date 2023/4/11 23:01
 */
@Slf4j
public class TaskBaseBusinessComponent<R, T> implements IBusinessComponent<TaskBaseAO<R, T>> {

    private static final long LOCK_WAIT_SECONDS = 3L;
    private static final long LOCK_LEASE_SECONDS = 5L;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private DelayTaskHookAlertService delayTaskHookAlertService;

    @Resource
    private PostActionTransactionSynchronizationHandler postActionTransactionSynchronizationHandler;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void execute(TaskBaseAO<R, T> request) {

    }

    protected boolean noNeedSaveProcess(TaskBaseEventReq req) {
        return BooleanUtil.isTrue(req.getHasNoProcess());
    }

    protected void doTask(Runnable runnable, TaskInfo dbTaskInfo) {
        if (taskQueryFacade.existParentTask(dbTaskInfo.getId(), dbTaskInfo.getParentId())) {
            Long rootTaskId = Asserts.notNullAndReturn(TaskUtil.getRootTaskId(dbTaskInfo), "根任务不存在");
            RLock rLock = redissonClient.getLock(TaskLockKeys.TASK_LOCK + rootTaskId);
            if (Objects.isNull(rLock)) {
                throw new ParamValiateException("获取锁失败");
            }

            boolean tryLock;
            try {
                tryLock = rLock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new ParamValiateException("尝试获取锁失败");
            }
            if (!tryLock) {
                throw new ParamValiateException("系统资源占用，请稍候再试");
            }

            try {
                runnable.run();
            } finally {
                if (rLock.isLocked() && rLock.isHeldByCurrentThread()) {
                    rLock.unlock();
                }
            }
        } else {
            runnable.run();
        }

    }

    protected void doTaskForCreate(Runnable runnable, Long parentId) {
        if (Objects.nonNull(parentId) && parentId > 0) {
            TaskInfo taskInfo = Asserts.notNullAndReturn(taskQueryFacade.getTaskInfo(parentId), "父任务不存在");
            Long rootTaskId = Asserts.notNullAndReturn(TaskUtil.getRootTaskId(taskInfo), "根任务不存在");
            RLock rLock = redissonClient.getLock(TaskLockKeys.TASK_LOCK + rootTaskId);
            if (Objects.isNull(rLock)) {
                throw new ParamValiateException("获取锁失败");
            }

            boolean tryLock;
            try {
                tryLock = rLock.tryLock(LOCK_WAIT_SECONDS, LOCK_LEASE_SECONDS, TimeUnit.SECONDS);
            } catch (Exception e) {
                throw new ParamValiateException("尝试获取锁失败");
            }
            if (!tryLock) {
                throw new ParamValiateException("系统资源占用，请稍候再试");
            }

            try {
                runnable.run();
            } finally {
                if (rLock.isLocked() && rLock.isHeldByCurrentThread()) {
                    rLock.unlock();
                }
            }
        } else {
            runnable.run();
        }
    }

    protected void doCallbackIfStateChange(TaskInfo dbTaskInfo, Integer afterState) {
        String taskExtraInfo = dbTaskInfo.getTaskExtraInfo();
        if (org.apache.commons.lang3.StringUtils.isBlank(taskExtraInfo)) {
            return;
        }
        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO) || org.apache.commons.lang3.StringUtils.isBlank(taskExtraInfoDTO.getStateChangeCallbackUrl())) {
            return;
        }

        JSONObject jsonBody = new JSONObject();
        jsonBody.put("taskId", dbTaskInfo.getId());
        jsonBody.put("bizId", dbTaskInfo.getBizId());
        jsonBody.put("beforeState", dbTaskInfo.getState());
        jsonBody.put("afterState", afterState);
        jsonBody.put("healthTodoId", taskExtraInfoDTO.getHealthTodoId());

        doCallback(taskExtraInfoDTO.getStateChangeCallbackUrl(), jsonBody.toJSONString());
    }

    private void doCallback(String callbackUrl, String stringBody) {
        try {
            String result = Forest.post(callbackUrl)
                    .backend(OkHttp3Backend.NAME)
                    .contentTypeJson()
                    .addBody(stringBody)
                    .connectTimeout(10000)
                    .readTimeout(10000)
                    .maxRetryCount(2)
                    .executeAsString();
            log.info("任务回调成功, callbackUrl={}, stringBody={}, result={}", callbackUrl, stringBody, result);
        } catch (Exception e) {
            log.error("任务回调异常, callbackUrl={}, stringBody={}", callbackUrl, stringBody, e);
            // 企微告警通知
            String message = MessageFormat.format("任务回调异常, callbackUrl={0}, stringBody={1}", callbackUrl, stringBody);
            delayTaskHookAlertService.send(message, ExceptionUtils.getStackTrace(e));
            throw new ParamValiateException("回调业务系统异常");
        }
    }

}
