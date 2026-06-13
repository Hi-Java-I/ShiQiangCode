package cn.strong.letao.work.task.facade;

import cn.strong.common.devkit.health.service.DevKitHealthUserService;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.*;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.entity.TaskProcess;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.order.model.request.health.BacklogRequest;
import cn.strong.letao.work.order.model.request.task.SyncStateCallbackReq;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.TaskProcessDao;
import cn.strong.letao.work.task.dao.ScheduleReadRecordDao;
import cn.strong.letao.work.task.dto.TaskCascadeParamDTO;
import cn.strong.letao.work.task.entity.ScheduleReadRecord;
import cn.strong.letao.work.task.entity.TaskParticipant;
import cn.strong.letao.work.task.feign.HealthThirdPartyClient;
import cn.strong.letao.work.task.pojo.TaskEventMessage;
import cn.strong.letao.work.task.redis.CacheService;
import cn.strong.letao.work.task.service.TaskParticipantService;
import cn.strong.letao.work.task.service.alert.DelayTaskHookAlertService;
import cn.strong.letao.work.task.utils.TaskUtil;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.update.LambdaUpdateChainWrapper;
import com.dtflys.forest.Forest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;
import static cn.strong.letao.work.task.utils.WorkOrderUtils.NULL_JSON;

/**
 * 任务服务
 *
 * @author Mars
 * @date 2023/3/30 13:31
 */
@Service
@Slf4j
public class TaskFacade {

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private TaskProcessDao workorderProcessService;

    @Resource
    private TaskParticipantService taskParticipantService;

    @Resource
    private ScheduleReadRecordDao scheduleReadRecordDao;

    @Resource
    private ThreadPoolExecutor dtpExecutor1;

    @Resource
    private DelayTaskHookAlertService delayTaskHookAlertService;

    @Resource
    private CacheService cacheService;

    @Resource
    private HealthThirdPartyClient healthThirdPartyClient;

    @Resource
    private DevKitHealthUserService devKitHealthUserService;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Transactional(rollbackFor = Exception.class)
    public void saveTask(TaskInfo taskInfo) {
        if (Objects.isNull(taskInfo.getBusinessType())) {
            taskInfo.setBusinessType(0);
        }
        if(Objects.isNull(taskInfo.getTaskExtraInfo())) {
            taskInfo.setTaskExtraInfo("{}");
        }
        // 保存任务信息
        taskInfoDao.save(taskInfo);

        // 保存任务负责人信息
        saveTaskParticipant(taskInfo);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveTaskAndSaveProcess(TaskInfo taskInfo, String processTitle, String processContent, Integer eventType) {
        saveTask(taskInfo);

        // 保存任务处理过程
        saveWorkOrderProcess(taskInfo, processTitle, processContent, eventType);
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTask(TaskInfo updateTask) {
        taskInfoDao.updateById(updateTask);

        List<Long> chargeUserIds = TaskUtil.getChargeUserIds(updateTask.getOtherRoleMap());
        if (Objects.nonNull(chargeUserIds)) {
            List<Long> dbChargeUserIds = taskParticipantService.getParticipantIdsByTaskIdAndParticipantType(updateTask.getId(), TaskParticipantTypeEnum.CHARGE_ER.getCode());
            updateTaskParticipant(updateTask, chargeUserIds, dbChargeUserIds);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateTaskAndSaveProcess(TaskInfo dbTaskInfo, TaskInfo updateTask, String processTitle, String processContent, Integer eventType) {
        updateTask(updateTask);

        if (Objects.nonNull(updateTask.getState())) {
            dbTaskInfo.setState(updateTask.getState());
        }
        if (Objects.nonNull(updateTask.getSubState())) {
            dbTaskInfo.setSubState(updateTask.getSubState());
        }
        if (Objects.nonNull(updateTask.getModifiedBy())) {
            dbTaskInfo.setModifiedBy(updateTask.getModifiedBy());
        }
        saveWorkOrderProcess(dbTaskInfo, processTitle, processContent, eventType);
    }

    private void updateTaskParticipant(TaskInfo updateTask, List<Long> chargeUserIds, List<Long> dbChargeUserIds) {
        Long taskId = updateTask.getId();
        // 获取要删除的负责人ID（旧的负责人ID列表 - 新的负责人ID列表）
        Collection<Long> removeChargeUserIds = org.apache.commons.collections4.CollectionUtils.subtract(dbChargeUserIds, chargeUserIds);
        if (CollectionUtils.isNotEmpty(removeChargeUserIds)) {
            taskParticipantService.removeByTaskIdAndParticipantIdsInAndParticipantType(taskId, removeChargeUserIds, TaskParticipantTypeEnum.CHARGE_ER.getCode());
        }

        // 获取要新增的负责人ID（新的负责人ID列表 - 旧的负责人ID列表）
        Collection<Long> addChargeUserIds = org.apache.commons.collections4.CollectionUtils.subtract(chargeUserIds, dbChargeUserIds);
        if (CollectionUtils.isNotEmpty(addChargeUserIds)) {
            batchSaveTaskParticipant(taskId, updateTask.getModifiedBy(), addChargeUserIds);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public List<TaskInfo> deleteTask(TaskInfo dbTaskInfo) {
        taskInfoDao.removeById(dbTaskInfo.getId());

        List<TaskInfo> allChildTasks = Lists.newArrayList();
        recurseDeleteChildrenByParentId(dbTaskInfo.getId(), allChildTasks);

        return allChildTasks;
    }

    private void recurseDeleteChildrenByParentId(Long parentTaskId, List<TaskInfo> allChildTasks) {
        List<TaskInfo> childTaskList = taskInfoDao.getWorkOrderByParentId(parentTaskId);
        if (CollectionUtils.isEmpty(childTaskList)) {
            return;
        }

        // 批量删除子任务
        List<Long> childTaskIds = CollectionUtils.convertToList(childTaskList, TaskInfo::getId);
        taskInfoDao.removeByIds(childTaskIds);

        allChildTasks.addAll(childTaskList);

        for (TaskInfo childTask : childTaskList) {
            recurseDeleteChildrenByParentId(childTask.getId(), childTaskList);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public TaskInfo deleteTaskAndSaveProcess(TaskInfo dbTaskInfo, Long userId, String processTitle, String processContent, Integer eventType) {
        dbTaskInfo.setModifiedBy(userId);
        taskInfoDao.lambdaUpdate()
                .eq(TaskInfo::getId, dbTaskInfo.getId())
                .set(TaskInfo::getModifiedBy, userId)
                .remove();
        saveWorkOrderProcess(dbTaskInfo, processTitle, processContent, eventType);
        return dbTaskInfo;
    }

    private void saveTaskParticipant(TaskInfo taskInfo) {
        List<Long> chargeUserIds = TaskUtil.getChargeUserIds(taskInfo.getOtherRoleMap());
        if (CollectionUtils.isEmpty(chargeUserIds)) {
            return;
        }
        Long taskId = taskInfo.getId();
        Long modifiedBy = taskInfo.getModifiedBy();
        batchSaveTaskParticipant(taskId, modifiedBy, chargeUserIds);
    }

    private void batchSaveTaskParticipant(Long taskId, Long modifiedBy, Collection<Long> chargeUserIds) {
        List<TaskParticipant> saveTaskParticipantList = Lists.newArrayList();
        for (Long chargeUserId : chargeUserIds) {
            TaskParticipant taskParticipant = new TaskParticipant()
                    .setTaskId(taskId)
                    .setParticipantType(TaskParticipantTypeEnum.CHARGE_ER.getCode())
                    .setParticipantId(chargeUserId);
            taskParticipant.setCreatedBy(modifiedBy).setModifiedBy(modifiedBy);
            saveTaskParticipantList.add(taskParticipant);
        }
        taskParticipantService.saveBatch(saveTaskParticipantList);
    }

    public void saveWorkOrderProcess(TaskInfo taskInfo, String processTitle, String processContent, Integer eventType) {
        TaskProcess process = new TaskProcess();
        process.setWorkorderId(taskInfo.getId());
        process.setWorkorderType(taskInfo.getType());
        process.setProcessEventType(eventType);
        process.setProcessState(taskInfo.getState());
        if (StringUtils.isNotBlank(processContent)) {
            process.setContent(processContent);
        } else {
            process.setContent(NULL_JSON);
        }
        process.setUserInfo(NULL_JSON);
        process.setSubState(taskInfo.getSubState());
        process.setProcessTitle(processTitle);
        process.setTenantId(taskInfo.getTenantId());
        process.setCreatedBy(taskInfo.getModifiedBy());
        process.setModifiedBy(taskInfo.getModifiedBy());
        workorderProcessService.save(process);
    }

    public String getParentPathByParentId(Long parentId) {
        if (parentId <= 0L) {
            return TaskConstants.DEFAULT_PARENT_PATH;
        }
        TaskInfo parentTaskInfo = taskInfoDao.getById(parentId);
        Asserts.notNull(parentTaskInfo, "父任务不存在");
        return parentTaskInfo.getParentPath() + parentId + "-";
    }

    public boolean deleteMessage(Long processId, String messageId, TaskAuthInfo taskAuthInfo) {
        TaskProcess workorderProcess = Asserts.notNullAndReturn(workorderProcessService.getById(processId), "任务处理过程不存在");
        String content = workorderProcess.getContent();
        if (StringUtils.isBlank(content)) {
            return false;
        }
        JSONObject contentJ = JSON.parseObject(content);
        if (CollectionUtils.isEmpty(contentJ)) {
            return false;
        }
        JSONArray messageArr = contentJ.getJSONArray("messages");
        if (CollectionUtils.isEmpty(messageArr)) {
            return false;
        }

        for (Object message : messageArr) {
            JSONObject messageJ = (JSONObject) message;
            if (StringUtils.equals(messageId, messageJ.getString("id"))) {
                if (messageJ.getBooleanValue("isDeleted")) {
                    return true;
                }
                messageJ.put("isDeleted", true);

                contentJ.put("messages", messageArr);
                return updateProcessContent(processId, contentJ);
            }
        }

        return false;
    }

    private boolean updateProcessContent(Long processId, JSONObject contentJ) {
        TaskProcess updateWorkorderProcess = new TaskProcess()
                .setId(processId)
                .setContent(contentJ.toJSONString());
        return workorderProcessService.updateById(updateWorkorderProcess);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateTaskState(List<Long> taskIds, Integer state, Long userId) {
        LambdaUpdateChainWrapper<TaskInfo> lambdaUpdateChainWrapper = taskInfoDao.lambdaUpdate()
                .in(TaskInfo::getId, taskIds)
                .set(TaskInfo::getState, state)
                .set(TaskInfo::getModifiedBy, userId);
        if (Objects.equals(state, WorkOrderState.FINISHED.getCode())) {
            lambdaUpdateChainWrapper.set(TaskInfo::getCompleteTime, LocalDateTime.now());
        } else {
            lambdaUpdateChainWrapper.set(TaskInfo::getCompleteTime, MIN_LOCAL_DATE_TIME);
        }
        lambdaUpdateChainWrapper.update();
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteTaskByIds(List<Long> taskIds, Long userId) {
        taskInfoDao.lambdaUpdate()
                .in(TaskInfo::getId, taskIds)
                .set(TaskInfo::getModifiedBy, userId)
                .remove();
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchAddProcess(List<Long> taskIdList, TaskCascadeParamDTO taskCascadeParamDTO, Integer updateState, String processTitle) {
        List<TaskProcess> taskProcessList = CollectionUtils.convertToList(taskIdList, taskId -> toTaskProcess(taskId, taskCascadeParamDTO, updateState, processTitle));
        workorderProcessService.saveBatch(taskProcessList);
    }

    private TaskProcess toTaskProcess(Long taskId, TaskCascadeParamDTO taskCascadeParamDTO, Integer updateState, String processTitle) {
        TaskProcess taskProcess = new TaskProcess();
        taskProcess.setWorkorderId(taskId);
        taskProcess.setWorkorderType(taskCascadeParamDTO.getType());
        taskProcess.setProcessTitle(processTitle);
        taskProcess.setProcessEventType(taskCascadeParamDTO.getEventType());
        taskProcess.setProcessState(updateState);
        taskProcess.setTenantId(taskCascadeParamDTO.getTenantId());
        taskProcess.setCreatedBy(taskCascadeParamDTO.getModifiedBy());
        taskProcess.setModifiedBy(taskCascadeParamDTO.getModifiedBy());
        taskProcess.setContent(JsonUtils.toJSONString(taskCascadeParamDTO));
        taskProcess.setUserInfo(NULL_JSON);
        taskProcess.setSubState(NULL_JSON);
        return taskProcess;
    }

    public boolean updateTaskExtraInfoById(Long taskId, String taskExtraInfo) {
        return taskInfoDao.lambdaUpdate()
                .set(TaskInfo::getTaskExtraInfo, taskExtraInfo)
                .eq(TaskInfo::getId, taskId)
                .update();
    }

    @Dlock(prefix = AppLockKeys.SCHEDULE_READ_LOCK, name = "#taskId")
    public Boolean scheduleRead(Long taskId, BaseUserInfo baseUserInfo) {
        TaskInfo taskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Long userId = baseUserInfo.getUserId();
        Asserts.isTrue(Objects.equals(taskInfo.getBelongUserId(), userId), "暂无权限");

        Long count = scheduleReadRecordDao.lambdaQuery()
                .eq(ScheduleReadRecord::getUserId, userId)
                .eq(ScheduleReadRecord::getTaskId, taskId)
                .count();
        if (count > 0) {
            return Boolean.TRUE;
        }

        cacheService.deleteCacheNum(userId, TagTypeEnum.SCHEDULE.getCode());

        ScheduleReadRecord scheduleReadRecord = new ScheduleReadRecord();
        scheduleReadRecord.setUserId(userId);
        scheduleReadRecord.setTaskId(taskId);
        scheduleReadRecord.setCreatedBy(userId);
        scheduleReadRecord.setModifiedBy(userId);
        return scheduleReadRecordDao.save(scheduleReadRecord);
    }

    @Dlock(prefix = AppLockKeys.SCHEDULE_READ_LOCK, name = "#taskId")
    public Boolean scheduleUnRead(Long taskId, BaseUserInfo baseUserInfo) {
        TaskInfo taskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Long userId = baseUserInfo.getUserId();
        Asserts.isTrue(Objects.equals(taskInfo.getBelongUserId(), userId), "暂无权限");

        Long count = scheduleReadRecordDao.lambdaQuery()
                .eq(ScheduleReadRecord::getUserId, userId)
                .eq(ScheduleReadRecord::getTaskId, taskId)
                .count();
        if (count == 0) {
            return Boolean.TRUE;
        }

        cacheService.deleteCacheNum(userId, TagTypeEnum.SCHEDULE.getCode());

        return scheduleReadRecordDao.lambdaUpdate()
                .eq(ScheduleReadRecord::getUserId, userId)
                .eq(ScheduleReadRecord::getTaskId, taskId)
                .remove();
    }

    public boolean scheduleFinish(Long taskId, BaseUserInfo baseUserInfo) {
        TaskInfo taskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
//        Asserts.isTrue(Objects.equals(Integer.valueOf(UserUtil.getOrgRootId() + ""), taskInfo.getTenantId()), ORG_ROOT_ID_NOT_MATCH);
        if (!Arrays.asList(WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode()).contains(taskInfo.getState())) {
            log.warn("任务状态不是待处理或处理中，无法完成，taskId:{}, state={}", taskId, taskInfo.getState());
            return false;
        }

        Long userId = baseUserInfo.getUserId();
        doCallbackIfNeed(taskInfo, userId);

        cacheService.deleteCacheNum(userId, TagTypeEnum.SCHEDULE.getCode());

        TaskInfo updateTask = new TaskInfo();
        updateTask.setId(taskId);
        updateTask.setState(WorkOrderState.FINISHED.getCode());
        updateTask.setCompleteTime(LocalDateTime.now());
        updateTask.setModifiedBy(userId);
        return taskInfoDao.updateById(updateTask);
    }

    private void doCallbackIfNeed(TaskInfo dbTaskInfo, Long userId) {
        String taskExtraInfo = dbTaskInfo.getTaskExtraInfo();
        if (org.apache.commons.lang3.StringUtils.isBlank(taskExtraInfo)) {
            return;
        }
        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO) || org.apache.commons.lang3.StringUtils.isBlank(taskExtraInfoDTO.getFinishCallbackUrl())) {
            return;
        }

        doCallback(dbTaskInfo.getId(), taskExtraInfoDTO.getFinishCallbackUrl(), userId);
    }

    private void doCallback(Long taskId, String callbackUrl, Long userId) {
        if (org.apache.commons.lang3.StringUtils.isBlank(callbackUrl)) {
            return;
        }
        try {
            String result = Forest.post(callbackUrl)
                    .addHeader("userId", userId)
                    .backend("okhttp3")
                    .connectTimeout(10000)
                    .readTimeout(10000)
                    .maxRetryCount(2)
                    .executeAsString();
            log.info("任务回调成功, taskId={}, callbackUrl={}, userId={}, result={}", taskId, callbackUrl, userId, result);
        } catch (Exception e) {
            log.error("任务回调异常, taskId={}, callbackUrl={}, userId={}, msg={}", taskId, callbackUrl, userId, e.getMessage(), e);
            // 企微告警通知
            String message = MessageFormat.format("任务回调异常, taskId={0}, callbackUrl={1}, userId={2}", taskId, callbackUrl, userId);
            delayTaskHookAlertService.send(message, ExceptionUtils.getStackTrace(e));
            throw new ParamValiateException("回调业务系统异常");
        }
    }

    public Long createHealthTodo(TaskEventMessage taskEventMessage) {
        BacklogRequest backlogRequest = new BacklogRequest();
        try {
            Long healthUserId = devKitHealthUserService.getHealthIdByInfraUserId(taskEventMessage.getBelongUserId());
            if (Objects.isNull(healthUserId)) {
                log.error("创建健康待办失败，未找到健康用户ID, taskEventMessage:{}", JSON.toJSONString(taskEventMessage));
                return null;
            }
            backlogRequest.setUcDoctorId(healthUserId);  // 中台用户ID映射成健康用户ID
            backlogRequest.setBusinessType(1);

            BacklogRequest.GenericBacklogRequest genericBacklogRequest = new BacklogRequest.GenericBacklogRequest();
            Integer type = taskEventMessage.getType();
            if (Objects.isNull(type)) {
                genericBacklogRequest.setBacklogType(12);
                genericBacklogRequest.setBacklogBusinessType(12);
            } else {
                genericBacklogRequest.setBacklogType(type);
                genericBacklogRequest.setBacklogBusinessType(type);
            }
            genericBacklogRequest.setBusinessId(taskEventMessage.getTaskId() + "");
            genericBacklogRequest.setBacklogOperation(80);

            // 设置待办过期时间
            LocalDateTime timeoutTime = taskEventMessage.getTimeoutTime();
            if (timeoutTime != null) {
                genericBacklogRequest.setExpiredTime(timeoutTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            String taskExtraInfo = taskEventMessage.getTaskExtraInfo();
            TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
            String msgTitle = null;
            String msgText = null;
            if (Objects.nonNull(taskExtraInfoDTO)) {
                msgTitle = taskExtraInfoDTO.getMsgTitle();
                msgText = taskExtraInfoDTO.getMsgText();
            }
            // 设置待办标题
            String todoTitle = taskQueryFacade.getTodoTitle(msgTitle, taskEventMessage.getTaskTypeId());
            genericBacklogRequest.setBacklogTitle(todoTitle);

            // 设置待办内容
            String todoText = taskQueryFacade.getTodoText(msgText, healthUserId, taskEventMessage.getTitle());
            genericBacklogRequest.setBacklogContent(todoText);

            // 设置待办跳转链接
            String healthTodoUrl = taskEventMessage.getHealthTodoUrl();
            if (StringUtils.isNotBlank(healthTodoUrl)) {
                genericBacklogRequest.setBacklogUrl(healthTodoUrl);
            }  else {
                List<UrlDTO> targetUrls = taskQueryFacade.getTargetUrls(taskEventMessage.getTaskTypeId(), taskEventMessage.getTaskExtraInfo());
                if (CollectionUtils.isNotEmpty(targetUrls)) {
                    targetUrls.stream()
                            .filter(urlDTO -> UrlTypeEnum.H5.getCode().equals(urlDTO.getType()))
                            .map(urlDTO -> urlDTO.getUrl())
                            .findFirst()
                            .ifPresent(genericBacklogRequest::setBacklogUrl);
                }
            }
            backlogRequest.setGenericBacklogRequest(genericBacklogRequest);
            JSONObject response = healthThirdPartyClient.addBacklogAndMessage(backlogRequest);
            if (null != response && BooleanUtils.isTrue(response.getBoolean("success"))) {
                log.info("创建健康待办成功 backlogRequest:{} response:{}", JSON.toJSONString(backlogRequest), response.toJSONString());
                return response.getLong("data");
            } else {
                log.error("创建健康待办失败 backlogRequest:{} response:{}", JSON.toJSONString(backlogRequest), response.toJSONString());
            }
        } catch (Exception e) {
            log.error("创建健康待办异常 backlogRequest:{}", JSON.toJSONString(backlogRequest), e);
        }
        return null;
    }

    public boolean syncStateCallback(SyncStateCallbackReq syncStateCallbackReq) {
        Long taskId = syncStateCallbackReq.getTaskId();
        Integer afterState = syncStateCallbackReq.getAfterState();
        WorkOrderState newState = BaseCode.getByCode(WorkOrderState.class, afterState);
        if (Objects.isNull(newState)) {
            log.error("待办状态非法 syncStateCallbackReq:{}", JSON.toJSONString(syncStateCallbackReq));
            return false;
        }
        TaskInfo taskInfo = taskInfoDao.getById(taskId);
        if (Objects.isNull(taskInfo)) {
            log.error("待办不存在 syncStateCallbackReq:{}", JSON.toJSONString(syncStateCallbackReq));
            return false;
        }
        Integer dbState = taskInfo.getState();
        if (afterState.equals(dbState)) {
            log.error("待办状态未发生变化 syncStateCallbackReq:{}", JSON.toJSONString(syncStateCallbackReq));
            return true;
        }
        if (WorkOrderState.FINISHED.equals(dbState) || WorkOrderState.INVALID.equals(dbState)) {
            log.info("待办状态为已完成或已失效, 不需要更新 syncStateCallbackReq:{} dbState:{}", JSON.toJSONString(syncStateCallbackReq), dbState);
            return true;
        }
        boolean result = taskInfoDao.lambdaUpdate().eq(TaskInfo::getId, taskId)
                .set(TaskInfo::getState, afterState)
                .set(TaskInfo::getModifiedOn, LocalDateTime.now())
                .set(WorkOrderState.FINISHED.equals(newState) || WorkOrderState.INVALID.equals(newState), TaskInfo::getCompleteTime, LocalDateTime.now())
                .update();
        log.info("同步待办状态成功, syncStateCallbackReq:{} result:{}", JSON.toJSONString(syncStateCallbackReq), result);
        return result;
    }

    private Integer getBacklogOperation(Integer afterState) {
        if (WorkOrderState.FINISHED.getCode().equals(afterState)) {
            return 81;
        }
        if (WorkOrderState.INVALID.getCode().equals(afterState) || WorkOrderState.DELETED.getCode().equals(afterState)) {
            return 82;
        }
        return null;
    }

    public boolean syncHealthStateCallback(SyncStateCallbackReq syncStateCallbackReq) {
        Integer afterState = syncStateCallbackReq.getAfterState();
        Integer backlogOperation = getBacklogOperation(afterState);
        if (Objects.isNull(backlogOperation)) {
            log.warn("健康暂无对应状态的操作 syncStateCallbackReq:{}", syncStateCallbackReq);
            return false;
        }

        Long taskId = syncStateCallbackReq.getTaskId();
        TaskInfo taskInfo = taskInfoDao.getById(taskId);

        BacklogRequest backlogRequest = new BacklogRequest();
        try {
            Long healthUserId = devKitHealthUserService.getHealthIdByInfraUserId(taskInfo.getBelongUserId());
            if (Objects.isNull(healthUserId)) {
                log.error("同步健康待办失败，未找到健康用户ID, taskInfo:{}", JSON.toJSONString(taskInfo));
                return false;
            }
            backlogRequest.setUcDoctorId(healthUserId);  // 中台用户ID映射成健康用户ID
            backlogRequest.setBusinessType(1);

            BacklogRequest.GenericBacklogRequest genericBacklogRequest = new BacklogRequest.GenericBacklogRequest();
            genericBacklogRequest.setBacklogType(12);
            genericBacklogRequest.setBacklogBusinessType(12);
            genericBacklogRequest.setBusinessId(taskId + "");
            genericBacklogRequest.setBacklogOperation(backlogOperation);

            backlogRequest.setGenericBacklogRequest(genericBacklogRequest);
            JSONObject response = healthThirdPartyClient.addBacklogAndMessage(backlogRequest);
            if (null != response && BooleanUtils.isTrue(response.getBoolean("success"))) {
                log.info("同步健康待办成功 backlogRequest:{} response:{}", JSON.toJSONString(backlogRequest), response.toJSONString());
                return true;
            } else {
                log.error("同步健康待办失败 backlogRequest:{} response:{}", JSON.toJSONString(backlogRequest), response.toJSONString());
            }
        } catch (Exception e) {
            log.error("同步健康待办异常 backlogRequest:{}", JSON.toJSONString(backlogRequest), e);
        }
        return false;
    }
}
