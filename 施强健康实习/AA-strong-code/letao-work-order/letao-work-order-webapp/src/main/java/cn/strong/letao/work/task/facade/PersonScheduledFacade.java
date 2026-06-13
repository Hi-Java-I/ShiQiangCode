package cn.strong.letao.work.task.facade;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.common.enums.BaseCode;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.remote.api.common.constant.ChannelTypeEnum;
import cn.strong.letao.msg.center.remote.api.common.constant.ContentFormatEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.*;
import cn.strong.letao.work.order.core.engine.context.TaskEventContext;
import cn.strong.letao.work.order.core.engine.domain.TaskBaseAO;
import cn.strong.letao.work.order.model.dto.*;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.ScheduleTypeResp;
import cn.strong.letao.work.order.model.response.task.SelectTaskResp;
import cn.strong.letao.work.order.model.response.task.TaskRelationResp;
import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.Rule;
import cn.strong.letao.work.task.calendar.RuleFactory;
import cn.strong.letao.work.task.dao.ScheduleRepeatEventDao;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.ScheduleRepeatEvent;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.task.pojo.TaskCommonAO;
import cn.strong.letao.work.task.pojo.TaskCreateAO;
import cn.strong.letao.work.task.pojo.TaskUpdateAO;
import cn.strong.letao.work.task.utils.TimeUtil;
import cn.strong.letao.work.task.utils.UserUtil;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

/**
 * @author szz
 * @date 2023/6/12 13:46
 */

@Service
public class PersonScheduledFacade {

    private static final Integer CALENDAR_TYPE = 1;

    @Value("${person.schedule.id}")
    public Long personScheduleId;

    @Value("${letao.personSchedule.appId}")
    public String personScheduleAppId;

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private OrgUserFacade orgUserFacade;

    @Resource
    private ScheduleRepeatEventDao scheduleRepeatEventDao;

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Transactional(rollbackFor = Exception.class)
    public void create(PersonScheduledCreateEventReq personScheduledCreateEventReq, BaseUserInfo baseUserInfo) {
        RepeatEventDTO repeatEventDTO = personScheduledCreateEventReq.getRepeatEvent();

        RemindersDTO reminders = personScheduledCreateEventReq.getReminders();
        checkRemindersParam(reminders, baseUserInfo);

        Long orgRootId = UserUtil.getOrgRootId();
        Long userId = baseUserInfo.getUserId();

        if (Objects.isNull(repeatEventDTO)) {
            // 非重复日程
            createSchedule(personScheduledCreateEventReq, orgRootId, userId, null);
        } else {
            checkParamIfRepeat(personScheduledCreateEventReq);

            // 重复日程
            LocalDateTime startTime = personScheduledCreateEventReq.getStartTime();
            LocalDateTime timeoutTime = personScheduledCreateEventReq.getTimeoutTime();
            LocalDateTime until = repeatEventDTO.getUntil();
            Integer count = repeatEventDTO.getCount();

            String freq = repeatEventDTO.getFreq();
            String eventName = BaseCode.getNameByCode(RepeatEventFreqEnum.class, freq);
            String eventRule = getEventRule(startTime, freq, count);

            RepeatEvent repeatEvent = new RepeatEvent();
            repeatEvent.setCalendarType(CALENDAR_TYPE);
            Date startDate = Date.from(startTime.atZone(ZoneId.systemDefault()).toInstant());
            repeatEvent.setStartDate(startDate);
            if (Objects.nonNull(until)) {
                repeatEvent.setEndDate(Date.from(until.atZone(ZoneId.systemDefault()).toInstant()));
            }
            repeatEvent.setRule(eventRule);

            Rule rule = RuleFactory.createRule(repeatEvent);
            List<LocalDateTime> repeatEventDateList = getRepeatEventDateList(startDate, rule);
            Asserts.isTrue(repeatEventDateList.size() <= 365, "重复日程数目过大");

            ScheduleRepeatEvent scheduleRepeatEvent = new ScheduleRepeatEvent();
            scheduleRepeatEvent.setEventName(eventName);
            scheduleRepeatEvent.setStartTime(personScheduledCreateEventReq.getStartTime());
            scheduleRepeatEvent.setEndTime(until);
            scheduleRepeatEvent.setEventCount(count);
            scheduleRepeatEvent.setCalendarType(CALENDAR_TYPE); // 公历

            scheduleRepeatEvent.setEventRule(eventRule);
            scheduleRepeatEventDao.save(scheduleRepeatEvent);

            Long scheduleEventId = scheduleRepeatEvent.getId();
            for (LocalDateTime repeatEventDateTime : repeatEventDateList) {
                int year = repeatEventDateTime.getYear();
                int dayOfYear = repeatEventDateTime.getDayOfYear();
                personScheduledCreateEventReq.setStartTime(repeatEventDateTime);
                personScheduledCreateEventReq.setTimeoutTime(timeoutTime.withYear(year).withDayOfYear(dayOfYear));

                createSchedule(personScheduledCreateEventReq, orgRootId, userId, scheduleEventId);
            }
        }
    }

    private void checkRemindersParam(RemindersDTO reminders, BaseUserInfo userInfo) {
        if (Objects.isNull(reminders)) {
            return;
        }
        OrgUserListDTO userList = reminders.getUserList();
        List<Integer> beforeMinutes = reminders.getBeforeMinutes();
        boolean isParentOrStudent = UserUtil.isParentOrStudent();
        if (isParentOrStudent) {
            if (CollectionUtils.isEmpty(beforeMinutes)) {
                return;
            }
            if (Objects.isNull(userList)) {
                userList = new OrgUserListDTO();
                reminders.setUserList(userList);
            }
            if (CollectionUtils.isNotEmpty(userList.getDeptInfoItemDTOList()) || CollectionUtils.isNotEmpty(userList.getUserInfoItemDTOList())) {
                throw new ParamValiateException("不能设置提醒人");
            }
            // 家长或学生身份：如果设置了提醒时间，则提醒人仅为当前用户
            UserInfoItemDTO userInfoItemDTO = new UserInfoItemDTO();
            userInfoItemDTO.setUserId(userInfo.getUserId());
            userInfoItemDTO.setUserName(userInfo.getUsername());
            userList.setUserInfoItemDTOList(Collections.singletonList(userInfoItemDTO));
        } else {
            if (Objects.isNull(userList)) {
                return;
            }
            List<DeptInfoItemDTO> deptInfoItemDTOList = userList.getDeptInfoItemDTOList();
            List<UserInfoItemDTO> userInfoItemDTOList = userList.getUserInfoItemDTOList();
            if (CollectionUtils.isEmpty(deptInfoItemDTOList) && CollectionUtils.isEmpty(userInfoItemDTOList)) {
                return;
            }
            Asserts.notEmpty(beforeMinutes, "提醒时间不能为空");
        }
    }

    private void checkParamIfRepeat(PersonScheduledCreateEventReq personScheduledCreateEventReq) {
        // 开始日期和结束日期不能跨天
        LocalDateTime startTime = personScheduledCreateEventReq.getStartTime();
        LocalDateTime timeoutTime = personScheduledCreateEventReq.getTimeoutTime();
        Asserts.isTrue(startTime.toLocalDate().equals(timeoutTime.toLocalDate()), "重复日程时，开始日期和结束日期不能跨天");

        RepeatEventDTO repeatEvent = personScheduledCreateEventReq.getRepeatEvent();
        Asserts.notNull(repeatEvent.getFreq(), "重复频率不能为空");
        Asserts.notNull(BaseCode.getByCode(RepeatEventFreqEnum.class, repeatEvent.getFreq()), "重复频率不合法");
        Asserts.isFalse(ObjectUtils.allNull(repeatEvent.getCount(), repeatEvent.getUntil()), "未指定重复截止时间或次数");
    }

    private List<LocalDateTime> getRepeatEventDateList(Date startDate, Rule rule) {
        List<Date> dateList = Lists.newArrayList(startDate);
        startDate = rule.nextOccurDate(startDate);
        while (startDate != null) {
            dateList.add(startDate);
            startDate = rule.nextOccurDate(startDate);
        }
        return CollectionUtils.convertToList(dateList, LocalDateTimeUtil::of);
    }

    private String getEventRule(LocalDateTime startTime, String freq, Integer count) {
        String eventRule = null;
        if (RepeatEventFreqEnum.DAILY.getCode().equals(freq)) {
            eventRule = "DAILY;";
        } else if (RepeatEventFreqEnum.WEEKLY.getCode().equals(freq)) {
            DayOfWeek dayOfWeek = startTime.getDayOfWeek();
            eventRule = "WEEKLY;BYDAY=" + dayOfWeek.toString().substring(0, 2) + ";";
        } else if (RepeatEventFreqEnum.MONTHLY.getCode().equals(freq)) {
            int dayOfMonth = startTime.getDayOfMonth();
            eventRule = "MONTHLY;BYMONTHDAY=" + dayOfMonth + ";";
        } else if (RepeatEventFreqEnum.YEARLY.getCode().equals(freq)) {
            int monthValue = startTime.getMonthValue();
            int dayOfMonth = startTime.getDayOfMonth();
            eventRule = "YEARLY;BYMONTH=" + monthValue + ";BYMONTHDAY=" + dayOfMonth + ";";
        }
        if (Objects.nonNull(count)) {
            eventRule = eventRule + "COUNT=" + count;
        }

        return eventRule;
    }

    private void createSchedule(PersonScheduledCreateEventReq personScheduledCreateEventReq, Long orgRootId, Long userId, Long scheduleRepeatEventId) {
        TaskCreateEventReq taskCreateEventReq = new TaskCreateEventReq();
        taskCreateEventReq.setBelongUserId(userId);
        BeanUtils.copyProperties(personScheduledCreateEventReq, taskCreateEventReq, "extra");

        ExtraInfoDTO extra = personScheduledCreateEventReq.getExtra();
        if (Objects.isNull(extra)) {
            extra = new ExtraInfoDTO();
        }
        extra.setReminders(personScheduledCreateEventReq.getReminders());
        extra.setRepeatEvent(personScheduledCreateEventReq.getRepeatEvent());
        extra.setPersonScheduleGroupId(personScheduledCreateEventReq.getPersonScheduleGroupId());

        taskCreateEventReq.setExtra(JSON.toJSONString(extra));
        HeaderMessage headerMessage = getScheduleHeaderMessage(userId);
        taskCreateEventReq.setTaskTypeId(personScheduleId);
        //个人日程创建默认待处理
        taskCreateEventReq.setState(WorkOrderState.PENDING.getCode());
        taskCreateEventReq.setHasNoProcess(Boolean.TRUE);

        setRelationTaskList(personScheduledCreateEventReq.getPersonScheduleGroupId(), scheduleRepeatEventId, taskCreateEventReq);

        setReminders(personScheduledCreateEventReq.getReminders(), orgRootId, userId, taskCreateEventReq);

        TaskBaseAO<TaskCreateEventReq, Long> taskBaseAO = new TaskCreateAO(taskCreateEventReq, headerMessage);
        TaskEventContext.<TaskCreateEventReq, Long>getTaskProcessor(TaskEventEnum.CREATE).doProcess(taskBaseAO);
    }

    private void setRelationTaskList(Long personScheduleGroupId, Long scheduleRepeatEventId, TaskCreateEventReq taskCreateEventReq) {
        List<RelationTaskCreateReq> relationTaskList = Lists.newArrayList();
        if (Objects.nonNull(personScheduleGroupId)) {
            RelationTaskCreateReq relationTaskCreateReq = new RelationTaskCreateReq();
            relationTaskCreateReq.setRelationId(personScheduleGroupId);
            relationTaskCreateReq.setRelationType(TaskRelationTypeEnum.PERSON_SCHEDULE_GROUP.getCode()); // 个人日程分组
            relationTaskList.add(relationTaskCreateReq);
        }
        if (Objects.nonNull(scheduleRepeatEventId)) {
            RelationTaskCreateReq relationTaskCreateReq = new RelationTaskCreateReq();
            relationTaskCreateReq.setRelationId(scheduleRepeatEventId);
            relationTaskCreateReq.setRelationType(TaskRelationTypeEnum.SCHEDULE_REPEAT_EVENT.getCode()); // 日程重复事件
            relationTaskList.add(relationTaskCreateReq);
        }
        if (CollectionUtils.isNotEmpty(relationTaskList)) {
            taskCreateEventReq.setRelationTaskList(relationTaskList);
        }
    }

    private void setReminders(RemindersDTO reminders, Long orgRootId, Long userId, TaskEditEventReq taskEditEventReq) {
        if (Objects.isNull(reminders)) {
            return;
        }

        Set<Long> userIds = orgUserFacade.getUserIds(reminders.getUserList());
        // 给自己也发送提醒
        if (CollectionUtils.isEmpty(userIds)) {
            userIds = Collections.singleton(userId);
        } else {
            userIds.add(userId);
        }
        String remindUserIds = StringUtils.join(userIds, ",");
        List<ReminderDTO> reminderDTOList = Lists.newArrayList();
        String remindContentTemplate = "【提醒】{0}日程将于{1}后开始，请知晓。";
        String title = taskEditEventReq.getTitle();
        LocalDateTime startTime = taskEditEventReq.getStartTime();

        RemindExtraInfoDTO remindExtraInfoDTO = new RemindExtraInfoDTO();
        remindExtraInfoDTO.setProducerCode(personScheduleAppId); // Web工作台应用编码
        remindExtraInfoDTO.setMsgBizCode("SCHEDULE_REMIND"); // 日程提醒
        remindExtraInfoDTO.setChannelTypes(Sets.newHashSet(ChannelTypeEnum.INTERNAL_MESSAGE.getCode())); // 乐桃站内信
        remindExtraInfoDTO.setTitle("日程提醒");
        remindExtraInfoDTO.setContentFormat(ContentFormatEnum.TEXT.getCode());
        String remindExtraInfo = JsonUtils.toJSONString(remindExtraInfoDTO);

        for (Integer beforeMinute : reminders.getBeforeMinutes()) {
            ReminderDTO reminderDTO = new ReminderDTO();

            String timeText = TimeUtil.getTextByMinute(beforeMinute);

            String remindContent = MessageFormat.format(remindContentTemplate, title, timeText);
            reminderDTO.setRemindContent(remindContent);
            reminderDTO.setRemindUserIds(remindUserIds);
            reminderDTO.setRemindContent(remindContent);
            reminderDTO.setRemindTime(startTime.minusMinutes(beforeMinute));
            reminderDTO.setOrgRootId(orgRootId);
            reminderDTO.setExtraInfo(remindExtraInfo);

            reminderDTOList.add(reminderDTO);
        }
        if (CollectionUtils.isNotEmpty(reminderDTOList)) {
            taskEditEventReq.setReminders(reminderDTOList);
        }
    }

    public Boolean deal(TaskDealEventReq taskDealEventReq, BaseUserInfo baseUserInfo) {
        check(taskDealEventReq.getTaskId(), baseUserInfo);
        TaskEventEnum taskEventEnum = TaskEventEnum.DEAL;
        TaskBaseAO<TaskDealEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDealEventReq, getHeaderMessage(baseUserInfo, taskDealEventReq.getTaskId()), taskEventEnum);
        return TaskEventContext.<TaskDealEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
    }

    public Boolean complete(TaskCompleteEventReq taskCompleteEventReq, BaseUserInfo baseUserInfo) {
        check(taskCompleteEventReq.getTaskId(), baseUserInfo);
        TaskEventEnum taskEventEnum = TaskEventEnum.COMPLETE;
        TaskBaseAO<TaskCompleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskCompleteEventReq, getHeaderMessage(baseUserInfo, taskCompleteEventReq.getTaskId()), taskEventEnum);
        return TaskEventContext.<TaskCompleteEventReq, Boolean>getTaskProcessor(taskEventEnum).doProcess(taskBaseAO);
    }

    public Boolean edit(PersonScheduleUpdateEventReq personScheduleUpdateEventReq, BaseUserInfo baseUserInfo) {
        RemindersDTO reminders = personScheduleUpdateEventReq.getReminders();
        checkRemindersParam(reminders, baseUserInfo);

        Integer opMode = personScheduleUpdateEventReq.getOpMode();
        Long taskId = personScheduleUpdateEventReq.getTaskId();
        HeaderMessage headerMessage = getScheduleHeaderMessage(baseUserInfo.getUserId());
        TaskInfo taskInfo = checkForUpdate(taskId, baseUserInfo);

        Long orgRootId = UserUtil.getOrgRootId();
        Long userId = baseUserInfo.getUserId();

        if (Objects.isNull(opMode) || OpModeEnum.SELF.getCode().equals(opMode)) {
            return updateSchedule(personScheduleUpdateEventReq, orgRootId, userId, taskInfo.getExtraInfo());
        } else if (OpModeEnum.SELF_AND_FUTURE.getCode().equals(opMode)) {
            Asserts.isTrue(isRepeatSchedule(taskInfo), "非重复日程无此操作模式");
            Long scheduleRepeatEventId = Asserts.notNullAndReturn(getScheduleRepeatEventId(taskId), "日程重复事件id不存在");
            Set<Long> scheduleTaskIds = getScheduleTaskIds(scheduleRepeatEventId);
            if (CollectionUtils.isEmpty(scheduleTaskIds)) {
                return Boolean.TRUE;
            }

            List<SelectTaskResp> scheduleTaskList = getScheduleTaskList(headerMessage, taskInfo, scheduleTaskIds);
            if (CollectionUtils.isEmpty(scheduleTaskList)) {
                return Boolean.TRUE;
            }

            LocalDateTime startTime = personScheduleUpdateEventReq.getStartTime();
            LocalDateTime timeoutTime = personScheduleUpdateEventReq.getTimeoutTime();

            for (SelectTaskResp selectTaskResp : scheduleTaskList) {
                int year = selectTaskResp.getStartTime().getYear();
                int dayOfYear = selectTaskResp.getStartTime().getDayOfYear();
                personScheduleUpdateEventReq.setTaskId(selectTaskResp.getTaskId());
                personScheduleUpdateEventReq.setStartTime(startTime.withYear(year).withDayOfYear(dayOfYear));
                personScheduleUpdateEventReq.setTimeoutTime(timeoutTime.withYear(year).withDayOfYear(dayOfYear));
                personScheduleUpdateEventReq.setTaskId(selectTaskResp.getTaskId());
                updateSchedule(personScheduleUpdateEventReq, orgRootId, userId, selectTaskResp.getExtraInfo());
            }

            return Boolean.TRUE;
        } else {
            throw new ParamValiateException("操作模式参数不合法");
        }
    }

    private void setExtra(PersonScheduleUpdateEventReq personScheduleUpdateEventReq, String extraInfo) {
        ExtraInfoDTO extraInfoDTO = JsonUtils.parseObject(extraInfo, ExtraInfoDTO.class);
        if (Objects.isNull(extraInfoDTO)) {
            extraInfoDTO = new ExtraInfoDTO();
        }
        ExtraInfoDTO extra = personScheduleUpdateEventReq.getExtra();
        extraInfoDTO.setMessages(Objects.isNull(extra) ? null : extra.getMessages());
        extraInfoDTO.setReminders(personScheduleUpdateEventReq.getReminders());
        extraInfoDTO.setPersonScheduleGroupId(personScheduleUpdateEventReq.getPersonScheduleGroupId());
        personScheduleUpdateEventReq.setExtra(extraInfoDTO);
    }

    private Long getPersonScheduleGroupId(String extraInfo) {
        if (StringUtils.isBlank(extraInfo)) {
            return null;
        }
        ExtraInfoDTO extraInfoDTO = JsonUtils.parseObject(extraInfo, ExtraInfoDTO.class);
        if (Objects.isNull(extraInfoDTO)) {
            return null;
        }
        return extraInfoDTO.getPersonScheduleGroupId();
    }

    private Boolean updateSchedule(PersonScheduleUpdateEventReq personScheduleUpdateEventReq, Long orgRootId, Long userId, String extraInfo) {
        Long dbPersonScheduleGroupId = getPersonScheduleGroupId(extraInfo);
        setExtra(personScheduleUpdateEventReq, extraInfo);

        TaskUpdateEventReq taskUpdateEventReq = new TaskUpdateEventReq();
        BeanUtils.copyProperties(personScheduleUpdateEventReq, taskUpdateEventReq, "extra");

        taskUpdateEventReq.setExtra(JSON.toJSONString(personScheduleUpdateEventReq.getExtra()));
        taskUpdateEventReq.setHasNoProcess(Boolean.TRUE);
        taskUpdateEventReq.setHasOnlyUpdate(Boolean.TRUE);
        taskUpdateEventReq.setHasUpdateRemind(Boolean.TRUE);
        setUpdateTaskRelation(dbPersonScheduleGroupId, taskUpdateEventReq, personScheduleUpdateEventReq.getPersonScheduleGroupId());
        setReminders(personScheduleUpdateEventReq.getReminders(), orgRootId, userId, taskUpdateEventReq);

        HeaderMessage headerMessage = getScheduleHeaderMessage(userId);
        TaskBaseAO<TaskUpdateEventReq, Boolean> taskBaseAO = new TaskUpdateAO(taskUpdateEventReq, headerMessage);
        return TaskEventContext.<TaskUpdateEventReq, Boolean>getTaskProcessor(TaskEventEnum.UPDATE).doProcess(taskBaseAO);
    }

    private void setUpdateTaskRelation(Long dbPersonScheduleGroupId, TaskUpdateEventReq taskUpdateEventReq, Long newPersonScheduleGroupId) {
        if (Objects.equals(newPersonScheduleGroupId, dbPersonScheduleGroupId)) {
            return;
        }

        if (Objects.isNull(newPersonScheduleGroupId)) {
            taskUpdateEventReq.setDeleteRelationTypeList(Collections.singletonList(TaskRelationTypeEnum.PERSON_SCHEDULE_GROUP.getCode()));
        } else {
            RelationTaskUpdateReq relationTaskUpdateReq = new RelationTaskUpdateReq();
            relationTaskUpdateReq.setRelationType(TaskRelationTypeEnum.PERSON_SCHEDULE_GROUP.getCode());
            relationTaskUpdateReq.setNewRelationId(newPersonScheduleGroupId);
            taskUpdateEventReq.setUpdateRelationTaskList(Collections.singletonList(relationTaskUpdateReq));
        }
    }

    public Boolean delete(PersonScheduledDeleteEventReq personScheduledDeleteEventReq, BaseUserInfo baseUserInfo) {
        Integer opMode = personScheduledDeleteEventReq.getOpMode();
        Long taskId = personScheduledDeleteEventReq.getTaskId();
        TaskInfo taskInfo = checkForDelete(taskId, baseUserInfo);
        HeaderMessage headerMessage = getScheduleHeaderMessage(baseUserInfo.getUserId());
        if (Objects.isNull(opMode) || OpModeEnum.SELF.getCode().equals(opMode)) {
            return deleteSchedule(taskId, headerMessage);
        } else {
            Asserts.notNull(BaseCode.getByCode(OpModeEnum.class, opMode), "操作模式参数不合法");
            Asserts.isTrue(isRepeatSchedule(taskInfo), "非重复日程无此操作模式");
            Long scheduleRepeatEventId = Asserts.notNullAndReturn(getScheduleRepeatEventId(taskId), "日程重复事件id不存在");
            Set<Long> scheduleTaskIds = getScheduleTaskIds(scheduleRepeatEventId);
            if (CollectionUtils.isEmpty(scheduleTaskIds)) {
                return Boolean.TRUE;
            }

            if (OpModeEnum.SELF_AND_FUTURE.getCode().equals(opMode)) {
                scheduleTaskIds = getScheduleTaskIds(headerMessage, taskInfo, scheduleTaskIds);
            }
            if (CollectionUtils.isEmpty(scheduleTaskIds)) {
                return Boolean.TRUE;
            }

            for (Long scheduleTaskId : scheduleTaskIds) {
                deleteSchedule(scheduleTaskId, headerMessage);
            }
            return Boolean.TRUE;
        }

    }

    private Boolean deleteSchedule(Long taskId, HeaderMessage headerMessage) {
        TaskDeleteEventReq taskDeleteEventReq = new TaskDeleteEventReq();
        taskDeleteEventReq.setTaskId(taskId);
        taskDeleteEventReq.setHasDeleteRelation(Boolean.TRUE);
        taskDeleteEventReq.setHasNoProcess(Boolean.TRUE);
        taskDeleteEventReq.setHasDeleteRemind(Boolean.TRUE);
        TaskBaseAO<TaskDeleteEventReq, Boolean> taskBaseAO = new TaskCommonAO<>(taskDeleteEventReq, headerMessage, TaskEventEnum.DELETE);
        return TaskEventContext.<TaskDeleteEventReq, Boolean>getTaskProcessor(TaskEventEnum.DELETE).doProcess(taskBaseAO);
    }

    private Set<Long> getScheduleTaskIds(HeaderMessage headerMessage, TaskInfo taskInfo, Set<Long> scheduleTaskIds) {
        List<SelectTaskResp> scheduleTaskList = getScheduleTaskList(headerMessage, taskInfo, scheduleTaskIds);
        return CollectionUtils.convertToSet(scheduleTaskList, SelectTaskResp::getTaskId);
    }

    private List<SelectTaskResp> getScheduleTaskList(HeaderMessage headerMessage, TaskInfo taskInfo, Set<Long> scheduleTaskIds) {
        SelectTaskListReq queryReq = new SelectTaskListReq();
        queryReq.setTaskIds(new ArrayList<>(scheduleTaskIds));
        queryReq.setStartTime(taskInfo.getStartTime());
        return taskQueryFacade.queryTaskList(queryReq, headerMessage.getTaskAuthInfo());
    }

    private Set<Long> getScheduleTaskIds(Long scheduleRepeatEventId) {
        SelectTaskRelationReq queryReq = new SelectTaskRelationReq();
        queryReq.setRelationId(scheduleRepeatEventId);
        queryReq.setRelationType(TaskRelationTypeEnum.SCHEDULE_REPEAT_EVENT.getCode());
        List<TaskRelationResp> taskRelationRespList = taskQueryFacade.queryTaskRelationList(queryReq, null);
        return CollectionUtils.convertToSet(taskRelationRespList, TaskRelationResp::getTaskId);
    }

    private Long getScheduleRepeatEventId(Long taskId) {
        SelectTaskRelationReq queryReq = new SelectTaskRelationReq();
        queryReq.setTaskId(taskId);
        queryReq.setRelationType(TaskRelationTypeEnum.SCHEDULE_REPEAT_EVENT.getCode());
        List<TaskRelationResp> taskRelationRespList = taskQueryFacade.queryTaskRelationList(queryReq, null);
        if (CollectionUtils.isEmpty(taskRelationRespList)) {
            return null;
        }
        return taskRelationRespList.get(0).getRelationId();
    }

    /**
     * 是否为重复日程
     * @param taskInfo
     */
    private boolean isRepeatSchedule(TaskInfo taskInfo) {
        String extraInfo = taskInfo.getExtraInfo();
        if (StringUtils.isBlank(extraInfo)) {
            return false;
        }
        ExtraInfoDTO extraInfoDTO = JsonUtils.parseObject(extraInfo, ExtraInfoDTO.class);
        if (Objects.isNull(extraInfoDTO)) {
            return false;
        }
        return Objects.nonNull(extraInfoDTO.getRepeatEvent());
    }

    private void check(Long taskId, BaseUserInfo baseUserInfo) {
        if (Objects.isNull(taskId)) {
            throw new ParamValiateException("任务ID不能为空");
        }
        TaskInfo dbTaskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Asserts.isTrue(Objects.equals(dbTaskInfo.getCreatedBy(), baseUserInfo.getUserId()) || Objects.equals(dbTaskInfo.getBelongUserId(), baseUserInfo.getUserId()), "您非相关日程用户，无法处理相关内容");
    }

    private TaskInfo checkForDelete(Long taskId, BaseUserInfo baseUserInfo) {
        if (Objects.isNull(taskId)) {
            throw new ParamValiateException("任务ID不能为空");
        }
        TaskInfo dbTaskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Asserts.isTrue(Objects.equals(dbTaskInfo.getCreatedBy(), baseUserInfo.getUserId()) || Objects.equals(dbTaskInfo.getBelongUserId(), baseUserInfo.getUserId()), "您非相关日程用户，无法处理相关内容");
        Asserts.isTrue(Objects.equals(dbTaskInfo.getTaskTypeId(), personScheduleId), "不是个人日程，暂不能删除");
        return dbTaskInfo;
    }

    private TaskInfo checkForUpdate(Long taskId, BaseUserInfo baseUserInfo) {
        if (Objects.isNull(taskId)) {
            throw new ParamValiateException("任务ID不能为空");
        }
        TaskInfo dbTaskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Asserts.isTrue(Objects.equals(dbTaskInfo.getCreatedBy(), baseUserInfo.getUserId()) || Objects.equals(dbTaskInfo.getBelongUserId(), baseUserInfo.getUserId()), "您非相关日程用户，无法处理相关内容");
        Asserts.isTrue(Objects.equals(dbTaskInfo.getTaskTypeId(), personScheduleId), "不是个人日程，暂不能编辑");
        return dbTaskInfo;
    }

    private HeaderMessage getHeaderMessage(BaseUserInfo baseUserInfo, Long taskId) {
        HeaderMessage headerMessage = new HeaderMessage();
        TaskAuthInfo taskAuthInfo = new TaskAuthInfo();
        taskAuthInfo.setOperatorId(baseUserInfo.getUserId());
        TaskInfo task = taskInfoDao.getById(taskId);
        if (Objects.equals(task.getTaskTypeId(), personScheduleId)) {
            //个人日程不区分机构
            taskAuthInfo.setOrgRootId(-1L);
            //个人日程使用任务系统ID
            taskAuthInfo.setSystemId(SystemEnum.TASK.getCode());
        } else {
            taskAuthInfo.setOrgRootId(task.getTenantId());
            taskAuthInfo.setSystemId(task.getSystemId());
        }
        headerMessage.setTaskAuthInfo(taskAuthInfo);
        return headerMessage;
    }

    private HeaderMessage getScheduleHeaderMessage(Long userId) {
        HeaderMessage headerMessage = new HeaderMessage();
        TaskAuthInfo taskAuthInfo = new TaskAuthInfo();
        taskAuthInfo.setOperatorId(userId);
        //个人日程不区分机构
        taskAuthInfo.setOrgRootId(-1L);
        //个人日程使用任务系统ID
        taskAuthInfo.setSystemId(SystemEnum.TASK.getCode());
        headerMessage.setTaskAuthInfo(taskAuthInfo);
        return headerMessage;
    }

    public List<ScheduleTypeResp> getScheduleTypes(BaseUserInfo baseUserInfo) {
        ScheduleTypeResp scheduleTypeResp = new ScheduleTypeResp();
        scheduleTypeResp.setId(personScheduleId);
        scheduleTypeResp.setName("个人日程");
        return Collections.singletonList(scheduleTypeResp);
    }

}
