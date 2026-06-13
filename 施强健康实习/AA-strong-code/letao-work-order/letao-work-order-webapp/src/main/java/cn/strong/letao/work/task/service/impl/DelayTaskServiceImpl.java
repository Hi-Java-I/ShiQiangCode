package cn.strong.letao.work.task.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.task.MqConstant;
import cn.strong.letao.work.order.constants.task.ScheduleTaskSourceTypeEnum;
import cn.strong.letao.work.order.constants.task.ScheduleTaskStatusEnum;
import cn.strong.letao.work.order.model.dto.DelayTaskDTO;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskCreateEventReq;
import cn.strong.letao.work.task.dao.DelayTaskDao;
import cn.strong.letao.work.task.dao.ScheduleTaskDao;
import cn.strong.letao.work.task.entity.DelayTask;
import cn.strong.letao.work.task.entity.ScheduleTask;
import cn.strong.letao.work.task.service.IDelayTaskService;
import cn.strong.letao.work.task.service.IScheduleTaskService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 计划任务表 服务类
 * </p>
 *
 * @author baomidou
 * @since 2023-09-17 11:43:03
 */
@Slf4j
@Service
public class DelayTaskServiceImpl implements IDelayTaskService {

    @Resource
    private DelayTaskDao delayTaskDao;

    @Resource
    private ScheduleTaskDao scheduleTaskDao;

    @Resource
    private IScheduleTaskService scheduleTaskService;

    @Value("${task-center.api.url}")
    private String taskCenterApiUrl;

    @Value("${letao.task.createTaskPath:/api/task/multiCreate}")
    private String createTaskPath;

    @Value("${mq.prefix:}" + MqConstant.DELAY_TASK_TOPIC)
    private String delayTaskTopic;

    private static final String LOCAL_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    @Override
    public void deleteDelayTasksByTaskId(Long taskId) {
        List<Long> delayTaskIdList = delayTaskDao.getIdListByTaskId(taskId);
        if (CollectionUtils.isEmpty(delayTaskIdList)) {
            return;
        }
        // 删除对应的延时任务记录
        delayTaskDao.removeByIds(delayTaskIdList);
        // 删除对应的计划任务记录
        scheduleTaskDao.deleteBySourceTypeAndSourceIds(ScheduleTaskSourceTypeEnum.DELAY_TASK.getCode(), delayTaskIdList);
    }

    @Override
    public void saveDelayTasks(Long mainTaskId, TaskAuthInfo taskAuthInfo, List<DelayTaskDTO> delayTaskList) {
        List<DelayTask> delayTaskEntities = Lists.newArrayList();

        for (DelayTaskDTO delayTaskDTO : delayTaskList) {
            DelayTask delayTask = new DelayTask();
            delayTask.setTaskId(mainTaskId);
            delayTask.setActionTime(delayTaskDTO.getActionTime());
            delayTask.setCreatedBy(taskAuthInfo.getOperatorId());

            List<TaskCreateEventReq> delayTaskReqList = delayTaskDTO.getDelayTaskReqList();
            if (BooleanUtil.isTrue(delayTaskDTO.getHasChildTask())) {
                delayTaskReqList.forEach(t -> t.setParentId(mainTaskId));
            }
            delayTaskReqList.forEach(t -> t.setSourceTaskId(mainTaskId));

            String extraInfo = JSON.toJSONStringWithDateFormat(delayTaskReqList, LOCAL_DATE_TIME_FORMAT, SerializerFeature.WriteDateUseDateFormat);
            delayTask.setExtraInfo(extraInfo);
            delayTask.setHookUrl(delayTaskDTO.getHookUrl());
            delayTask.setOrgRootId(taskAuthInfo.getOrgRootId());
            delayTaskEntities.add(delayTask);
        }

        // 批量保存日程提醒
        delayTaskDao.saveBatch(delayTaskEntities);

        // 批量保存计划任务
        List<ScheduleTask> scheduleTaskList = Lists.newArrayList();
        for (DelayTask delayTask : delayTaskEntities) {
            ScheduleTask scheduleTask = new ScheduleTask();
            // 延时任务
            scheduleTask.setSourceType(ScheduleTaskSourceTypeEnum.DELAY_TASK.getCode());
            scheduleTask.setSourceId(delayTask.getId());
            scheduleTask.setActionTime(delayTask.getActionTime());
            scheduleTask.setTaskStatus(ScheduleTaskStatusEnum.PENDING.getCode());
            scheduleTask.setCallbackUrl(taskCenterApiUrl + createTaskPath);

            Map<String, Object> headerMap = Maps.newHashMap();
            headerMap.put("operator-id", taskAuthInfo.getOperatorId());
            headerMap.put("org-root-id", taskAuthInfo.getOrgRootId());
            headerMap.put("system-id", taskAuthInfo.getSystemId());
            scheduleTask.setHeaderParams(JsonUtils.toJSONString(headerMap));
            scheduleTask.setBodyParams(delayTask.getExtraInfo());

            String hookUrl = delayTask.getHookUrl();
            if (StringUtils.isNotBlank(hookUrl)) {
                if (hookUrl.contains("?")) {
                    hookUrl = hookUrl + "&taskId=" + mainTaskId;
                } else {
                    hookUrl = hookUrl + "?taskId=" + mainTaskId;
                }
                scheduleTask.setHookUrl(hookUrl);
            }

            scheduleTask.setOrgRootId(delayTask.getOrgRootId());
            scheduleTaskList.add(scheduleTask);
        }

        if (CollectionUtils.isNotEmpty(scheduleTaskList)) {
            scheduleTaskService.batchSave(scheduleTaskList, delayTaskTopic);
        }
    }
}
