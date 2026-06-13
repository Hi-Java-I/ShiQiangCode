package cn.strong.letao.work.task.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.base.Page;
import cn.strong.common.base.SortedPageRequest;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.task.*;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.dto.TaskAndParticipantDTO;
import cn.strong.letao.work.order.model.dto.TaskTypeConfigDTO;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.order.model.request.task.*;
import cn.strong.letao.work.order.model.response.task.*;
import cn.strong.letao.work.task.constant.RedisTagType;
import cn.strong.letao.work.task.constant.ToDoContentConstant;
import cn.strong.letao.work.task.convert.SelectTaskConvert;
import cn.strong.letao.work.task.convert.SelectTaskProcessConvert;
import cn.strong.letao.work.task.convert.SelectTaskRelationConvert;
import cn.strong.letao.work.task.dao.ScheduleReadRecordDao;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.dao.TaskProcessDao;
import cn.strong.letao.work.task.dao.TaskRelationDao;
import cn.strong.letao.work.task.dao.mapper.TaskMapper;
import cn.strong.letao.work.task.dto.TaskTypeConfigParentRelation;
import cn.strong.letao.work.task.entity.*;
import cn.strong.letao.work.task.redis.CacheService;
import cn.strong.letao.work.task.service.ITaskTypeConfigService;
import cn.strong.letao.work.task.service.TaskParticipantService;
import cn.strong.letao.work.task.utils.*;
import cn.strong.model.auth.BaseUserInfo;
import cn.strong.mybatis.page.PageAdapter;
import cn.strong.springboot.redis.utils.CacheLettuceUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MAX_LOCAL_DATE_TIME;
import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * 任务查询服务
 *
 * @author Mars
 * @date 2023/3/30 13:31
 */
@Service
@Slf4j
public class TaskQueryFacade {

    private static final List<Integer> FINAL_TASK_STATES = Arrays.asList(WorkOrderState.FINISHED.getCode(), WorkOrderState.REVOKE.getCode(), WorkOrderState.INVALID.getCode());

    private static final List<Integer> INVALID_SCHEDULE_STATES = Arrays.asList(WorkOrderState.REVOKE.getCode(), WorkOrderState.DENY.getCode());

    @Resource
    private TaskInfoDao taskInfoDao;

    @Resource
    private TaskProcessDao taskProcessDao;

    @Resource
    private TaskParticipantService taskParticipantService;

    @Resource
    private TaskMapper taskMapper;

    @Resource
    private ITaskTypeConfigService taskTypeConfigService;

    @Resource
    private UserQueryFacade userQueryFacade;

    @Resource
    private TaskRelationDao taskRelationDao;

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;

    @Resource
    private ScheduleReadRecordDao scheduleReadRecordDao;

    @Resource
    private CacheService cacheService;
    @Resource
    private OrgFacade orgFacade;

    @Value("${person.schedule.id}")
    public Long personScheduleId;

    /**
     * 分页查询任务
     *
     * @param queryReq     分页查询请求
     * @param taskAuthInfo
     * @return
     */
    public Page<SelectTaskResp> queryTaskPage(SelectTaskPageReq queryReq, TaskAuthInfo taskAuthInfo) {
        PageAdapter<TaskInfo> pageAdapter = PageAdapter.of(queryReq);

        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getTaskIds(), queryReq.getBelongUserIds(), queryReq.getCreatedBys(), queryReq.getTypes(),
                queryReq.getStates(), queryReq.getBizIds())) {
            return SelectTaskConvert.INSTANCE.toDTOPage(pageAdapter);
        }

        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .eq(Objects.nonNull(taskAuthInfo.getSystemId()), TaskInfo::getSystemId, taskAuthInfo.getSystemId())
                .eq(Objects.nonNull(queryReq.getBizId()), TaskInfo::getBizId, queryReq.getBizId())
                .eq(Objects.nonNull(taskAuthInfo.getOrgRootId()), TaskInfo::getTenantId, taskAuthInfo.getOrgRootId())
                .eq(Objects.nonNull(queryReq.getBelongUserId()), TaskInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getParentId()), TaskInfo::getParentId, queryReq.getParentId())
                .eq(Objects.nonNull(queryReq.getSubType()), TaskInfo::getBusinessType, queryReq.getSubType())
                .eq(Objects.nonNull(queryReq.getType()), TaskInfo::getType, queryReq.getType())
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .eq(Objects.nonNull(queryReq.getCreatedBy()), TaskInfo::getCreatedBy, queryReq.getCreatedBy())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskIds()), TaskInfo::getId, queryReq.getTaskIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getCreatedBys()), TaskInfo::getCreatedBy, queryReq.getCreatedBys())
                .in(CollectionUtils.isNotEmpty(queryReq.getSubTypes()), TaskInfo::getBusinessType, queryReq.getSubTypes())
                .in(CollectionUtils.isNotEmpty(queryReq.getTypes()), TaskInfo::getType, queryReq.getTypes())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getStartTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getTimeoutTime, queryReq.getEndTime())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskTypes()), TaskInfo::getTaskTypeId, queryReq.getTaskTypes())
                .in(CollectionUtils.isNotEmpty(queryReq.getBizIds()), TaskInfo::getBizId, queryReq.getBizIds())
                .like(StringUtils.isNotEmpty(queryReq.getTitle()), TaskInfo::getTitle, queryReq.getTitle());

        PageUtilPlus.setOrderBy(queryWrapper, queryReq, TaskInfo.class);
        if (CollectionUtils.isEmpty(queryWrapper.getExpression().getOrderBy())) {
            queryWrapper.orderByDesc(TaskInfo::getId);
        }

        // 支持多个任务主状态及子状态混合筛选（主状态与子状态为OR查询）
        if (BooleanUtil.isTrue(queryReq.getHasCompositeStateQuery())) {
            setCompositeStatesQuery(queryReq, queryWrapper);
        } else {
            queryWrapper.in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .eq(Objects.nonNull(queryReq.getSubStateSecondState()), TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState());
        }
        Page<TaskInfo> taskPage = taskInfoDao.page(pageAdapter, queryWrapper);
        DateParseUtil.processDefaultTimeToNull(taskPage.getDataList());
        return SelectTaskConvert.INSTANCE.toDTOPage(taskPage);
    }

    private void setCompositeStatesQuery(SelectTaskPageReq queryReq, LambdaQueryWrapper<TaskInfo> queryWrapper) {
        List<Integer> states = queryReq.getStates();
        if (CollectionUtils.isNotEmpty(states)) {
            if (Objects.nonNull(queryReq.getSubStateSecondState())) {
                queryWrapper.and(wp -> wp.in(TaskInfo::getState, states)
                        .or(wpp -> wpp.eq(TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState())
                                .notIn(TaskInfo::getState, FINAL_TASK_STATES))
                );
            } else {
                Collection<Integer> notFinalStates = org.apache.commons.collections4.CollectionUtils.subtract(states, FINAL_TASK_STATES);
                if (CollectionUtils.isEmpty(notFinalStates)) {
                    queryWrapper.in(TaskInfo::getState, states);
                } else {
                    Collection<Integer> finalStates = org.apache.commons.collections4.CollectionUtils.intersection(states, FINAL_TASK_STATES);
                    queryWrapper.and(w -> w.in(TaskInfo::getState, notFinalStates)
                            .and(wp -> wp.isNull(TaskInfo::getSubStateSecondState)
                                    .or().ne(TaskInfo::getSubStateSecondState, SecondStateEnum.EXPIRED.getCode()))
                            .or()
                            .in(CollectionUtils.isNotEmpty(finalStates), TaskInfo::getState, finalStates)
                    );
                }
            }
        } else if (Objects.nonNull(queryReq.getSubStateSecondState())) {
            queryWrapper.and(wp -> wp.eq(TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState())
                    .notIn(TaskInfo::getState, FINAL_TASK_STATES));
        }
    }

    /**
     * 条件查询任务
     *
     * @param queryReq     查询条件
     * @param taskAuthInfo
     * @return
     */
    public List<SelectTaskResp> queryTaskList(SelectTaskListReq queryReq, TaskAuthInfo taskAuthInfo) {
        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getTaskIds(), queryReq.getBelongUserIds(), queryReq.getCreatedBys(), queryReq.getTypes(),
                queryReq.getTaskTypeIds(), queryReq.getStates(), queryReq.getBizIds())) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .eq(Objects.nonNull(queryReq.getTaskId()), TaskInfo::getId, queryReq.getTaskId())
                .eq(Objects.nonNull(taskAuthInfo.getSystemId()), TaskInfo::getSystemId, taskAuthInfo.getSystemId())
                .eq(Objects.nonNull(queryReq.getBizId()), TaskInfo::getBizId, queryReq.getBizId())
                .eq(Objects.nonNull(taskAuthInfo.getOrgRootId()), TaskInfo::getTenantId, taskAuthInfo.getOrgRootId())
                .eq(Objects.nonNull(queryReq.getBelongUserId()), TaskInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getParentId()), TaskInfo::getParentId, queryReq.getParentId())
                .eq(Objects.nonNull(queryReq.getSubType()), TaskInfo::getBusinessType, queryReq.getSubType())
                .eq(Objects.nonNull(queryReq.getType()), TaskInfo::getType, queryReq.getType())
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .eq(Objects.nonNull(queryReq.getSubStateSecondState()), TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState())
                .eq(Objects.nonNull(queryReq.getCreatedBy()), TaskInfo::getCreatedBy, queryReq.getCreatedBy())
                .eq(Objects.nonNull(queryReq.getStartTimeEq()), TaskInfo::getStartTime, queryReq.getStartTimeEq())
                .eq(Objects.nonNull(queryReq.getTimeoutTimeEq()), TaskInfo::getTimeoutTime, queryReq.getTimeoutTimeEq())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskIds()), TaskInfo::getId, queryReq.getTaskIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getBelongUserIds()), TaskInfo::getBelongUserId, queryReq.getBelongUserIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getCreatedBys()), TaskInfo::getCreatedBy, queryReq.getCreatedBys())
                .in(CollectionUtils.isNotEmpty(queryReq.getSubTypes()), TaskInfo::getBusinessType, queryReq.getSubTypes())
                .in(CollectionUtils.isNotEmpty(queryReq.getTypes()), TaskInfo::getType, queryReq.getTypes())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskTypeIds()), TaskInfo::getTaskTypeId, queryReq.getTaskTypeIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                .in(CollectionUtils.isNotEmpty(queryReq.getBizIds()), TaskInfo::getBizId, queryReq.getBizIds())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getStartTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getTimeoutTime, queryReq.getEndTime())
                .ge(Objects.nonNull(queryReq.getStartTimeFrom()), TaskInfo::getStartTime, queryReq.getStartTimeFrom())
                .le(Objects.nonNull(queryReq.getStartTimeTo()), TaskInfo::getStartTime, queryReq.getStartTimeTo())
                .ge(Objects.nonNull(queryReq.getTimeoutTimeFrom()), TaskInfo::getTimeoutTime, queryReq.getTimeoutTimeFrom())
                .le(Objects.nonNull(queryReq.getTimeoutTimeTo()), TaskInfo::getTimeoutTime, queryReq.getTimeoutTimeTo())
                .like(StringUtils.isNotEmpty(queryReq.getTitle()), TaskInfo::getTitle, queryReq.getTitle());
        // 设置排序规则
        PageUtilPlus.setOrderBy(queryWrapper, queryReq.getSortMap(), TaskInfo.class);
        // 设置最多返回的记录数
        if (Objects.nonNull(queryReq.getLimit())) {
            queryWrapper.last(" LIMIT " + queryReq.getLimit());
        }
        List<TaskInfo> taskList = taskInfoDao.list(queryWrapper);
        DateParseUtil.processDefaultTimeToNull(taskList);
        return SelectTaskConvert.INSTANCE.toDTOs(taskList);
    }

    public List<Long> queryTaskParticipantIds(SelectTaskParticipantReq queryReq, TaskAuthInfo taskAuthInfo) {
        return taskParticipantService.getParticipantIdsByTaskIdAndParticipantType(queryReq.getTaskId(), queryReq.getParticipantType());
    }

    public Page<SelectTaskProcessResp> queryTaskProcessPage(SelectTaskProcessPageReq queryReq, TaskAuthInfo taskAuthInfo) {
        PageAdapter<TaskProcess> pageAdapter = PageAdapter.of(queryReq);

        LambdaQueryWrapper<TaskProcess> queryWrapper = Wrappers.<TaskProcess>lambdaQuery()
                .eq(TaskProcess::getTenantId, taskAuthInfo.getOrgRootId())
                .eq(Objects.nonNull(queryReq.getTaskId()), TaskProcess::getWorkorderId, queryReq.getTaskId())
                .eq(Objects.nonNull(queryReq.getType()), TaskProcess::getWorkorderType, queryReq.getType())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskIds()), TaskProcess::getWorkorderId, queryReq.getTaskIds());
        PageUtilPlus.setOrderBy(queryWrapper, queryReq, TaskProcess.class);
        if (CollectionUtils.isEmpty(queryWrapper.getExpression().getOrderBy())) {
            queryWrapper.orderByDesc(TaskProcess::getId);
        }
        Page<TaskProcess> workorderProcessPage = taskProcessDao.page(pageAdapter, queryWrapper);
        setSubStateSecondState(workorderProcessPage);

        return SelectTaskProcessConvert.INSTANCE.toDTOPage(workorderProcessPage);
    }

    public static void setSubStateSecondState(Page<TaskProcess> workorderProcessPage) {
        List<TaskProcess> dataList = workorderProcessPage.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        dataList.forEach(data -> {
            String subState = data.getSubState();
            SubStateBo subStateBo = JSON.parseObject(subState, SubStateBo.class);
            if (Objects.nonNull(subStateBo)) {
                data.setSubStateSecondState(subStateBo.getSecondState());
            }
        });
    }

    public List<SelectTaskProcessResp> queryTaskProcessList(SelectTaskProcessListReq queryReq, TaskAuthInfo taskAuthInfo) {
        LambdaQueryWrapper<TaskProcess> queryWrapper = Wrappers.<TaskProcess>lambdaQuery()
                .eq(Objects.nonNull(queryReq.getTaskId()), TaskProcess::getWorkorderId, queryReq.getTaskId())
                .eq(Objects.nonNull(queryReq.getType()), TaskProcess::getWorkorderType, queryReq.getType())
                .eq(TaskProcess::getTenantId, taskAuthInfo.getOrgRootId())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskIds()), TaskProcess::getWorkorderId, queryReq.getTaskIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getProcessEventTypes()), TaskProcess::getProcessEventType, queryReq.getProcessEventTypes())
                .orderByDesc(TaskProcess::getId);
        List<TaskProcess> processList = taskProcessDao.list(queryWrapper);
        return SelectTaskProcessConvert.INSTANCE.toDTOs(processList);
    }

    public Page<TaskAndParticipantDTO> queryTaskAndParticipantPage(QueryTaskAndParticipantReq queryReq, TaskAuthInfo taskAuthInfo) {
        PageAdapter<TaskAndParticipantDTO> pageAdapter = PageAdapter.of(queryReq);
        setFinalAndUnFinalStates(queryReq);
        PageAdapter<TaskAndParticipantDTO> taskPage = taskMapper.queryTaskAndParticipantList(pageAdapter, queryReq, taskAuthInfo);
        transferDefaultTimeToNull(taskPage.getDataList());
        return taskPage;
    }

    public List<TaskAndParticipantDTO> taskAndParticipantList(QueryTaskAndParticipantReq queryReq, TaskAuthInfo taskAuthInfo) {
        setFinalAndUnFinalStates(queryReq);
        List<TaskAndParticipantDTO> taskList = taskMapper.queryTaskAndParticipantList(queryReq, taskAuthInfo);
        transferDefaultTimeToNull(taskList);
        return taskList;
    }

    private void setFinalAndUnFinalStates(QueryTaskAndParticipantReq queryReq) {
        if (CollectionUtils.isNotEmpty(queryReq.getStates()) && Objects.isNull(queryReq.getSubStateSecondState())) {
            Collection<Integer> notFinalStates = org.apache.commons.collections4.CollectionUtils.subtract(queryReq.getStates(), FINAL_TASK_STATES);
            if (CollectionUtils.isEmpty(notFinalStates)) {
                return;
            }
            queryReq.setUnFinalStates(notFinalStates);
            queryReq.setFinalStates(org.apache.commons.collections4.CollectionUtils.intersection(queryReq.getStates(), FINAL_TASK_STATES));
        }
    }

    private void setFinalAndUnFinalStates(SelectTaskPageReq queryReq) {
        if (CollectionUtils.isNotEmpty(queryReq.getStates()) && Objects.isNull(queryReq.getSubStateSecondState())) {
            List<Integer> finalTaskStates = queryReq.getFinalTaskStates();
            if (CollectionUtils.isEmpty(finalTaskStates)) {
                finalTaskStates = FINAL_TASK_STATES;
            }
            Collection<Integer> notFinalStates = org.apache.commons.collections4.CollectionUtils.subtract(queryReq.getStates(), finalTaskStates);
            if (CollectionUtils.isEmpty(notFinalStates)) {
                return;
            }
            queryReq.setUnFinalStates(notFinalStates);
            queryReq.setFinalStates(org.apache.commons.collections4.CollectionUtils.intersection(queryReq.getStates(), finalTaskStates));
        }
    }

    private void transferDefaultTimeToNull(List<TaskAndParticipantDTO> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        dataList.forEach(data -> {
            if (Objects.equals(data.getStartTime(), MIN_LOCAL_DATE_TIME)) {
                data.setStartTime(null);
            }
            if (Objects.equals(data.getTimeoutTime(), MAX_LOCAL_DATE_TIME)) {
                data.setTimeoutTime(null);
            }
        });
    }

    private void transferDefaultTimeToNullForTask(List<SelectTaskResp> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        dataList.forEach(data -> {
            if (Objects.equals(data.getStartTime(), MIN_LOCAL_DATE_TIME)) {
                data.setStartTime(null);
            }
            if (Objects.equals(data.getTimeoutTime(), MAX_LOCAL_DATE_TIME)) {
                data.setTimeoutTime(null);
            }
        });
    }

    public List<Long> getParentIdsByBelongUserIdOrChargeUserId(TaskAuthInfo taskAuthInfo) {
        Asserts.notNull(taskAuthInfo);
        Asserts.notNull(taskAuthInfo.getOperatorId());
        return taskMapper.getParentIdsByBelongUserIdOrChargeUserId(taskAuthInfo.getOperatorId());
    }

    public Page<TaskAndParticipantDTO> queryParticipateParentPage(QueryTaskAndParticipantReq queryReq, List<Long> ids, TaskAuthInfo taskAuthInfo) {
        PageAdapter<TaskAndParticipantDTO> pageAdapter = PageAdapter.of(queryReq);
        setFinalAndUnFinalStates(queryReq);
        PageAdapter<TaskAndParticipantDTO> taskPage = taskMapper.queryParticipateParentList(pageAdapter, queryReq, ids, taskAuthInfo);
        transferDefaultTimeToNull(taskPage.getDataList());
        return taskPage;
    }

    public Page<SelectTaskResp> queryTaskListByCreatedByOrIds(SelectTaskPageReq queryReq, Set<Long> ids, TaskAuthInfo taskAuthInfo) {
        PageAdapter<SelectTaskResp> pageAdapter = PageAdapter.of(queryReq);
        setFinalAndUnFinalStates(queryReq);
        PageAdapter<SelectTaskResp> taskPage = taskMapper.queryTaskListByCreatedByOrIds(pageAdapter, queryReq, ids, taskAuthInfo);
        transferDefaultTimeToNullForTask(taskPage.getDataList());
        return taskPage;
    }

    public List<ToDoTaskResp> getAuthScheduleQueryTaskList(SelectScheduleListReq queryReq, BaseUserInfo baseUserInfo) {
        List<TaskInfo> taskList = getScheduleTaskList(queryReq, baseUserInfo);
        if (CollectionUtils.isEmpty(taskList)) {
            return Collections.emptyList();
        }

        DateParseUtil.processDefaultTimeToNull(taskList);
        List<ToDoTaskResp> res = new ArrayList();

        Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskList, TaskInfo::getTaskTypeId);
        Map<Long, TaskTypeConfig> taskTypeConfigMap = taskTypeConfigFacade.getTaskTypeConfigMapByIds(taskTypeIds);

        for (TaskInfo taskInfo : taskList) {
            ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
            BeanUtils.copyProperties(taskInfo, toDoTaskResp);
            toDoTaskResp.setTaskId(taskInfo.getId());
            toDoTaskResp.setExtraInfoDTO(JsonUtils.parseObject(taskInfo.getExtraInfo(), ExtraInfoDTO.class));
            TaskExtraInfoDTO taskExtraInfoDTO = JsonUtils.parseObject(taskInfo.getTaskExtraInfo(), TaskExtraInfoDTO.class);
            if (Objects.nonNull(taskExtraInfoDTO)) {
                toDoTaskResp.setLabelText(taskExtraInfoDTO.getLabelText());
            }
            TaskTypeConfig taskTypeConfig = taskTypeConfigMap.get(taskInfo.getTaskTypeId());
            if (Objects.nonNull(taskTypeConfig)) {
                toDoTaskResp.setBusinessCode(taskTypeConfig.getBusinessCode());
                toDoTaskResp.setAppId(taskTypeConfig.getAppId());
            }
            res.add(toDoTaskResp);
        }

        return res;
    }

    @NotNull
    private List<TaskInfo> getScheduleTaskList(SelectScheduleListReq queryReq, BaseUserInfo baseUserInfo) {
        Set<String> keys = queryReq.getKeys();
        if (CollectionUtils.isNotEmpty(keys)) {
            setTaskTypesAndPersonscheduleGroupIds(queryReq, keys);
        } else if (ObjectUtils.allNull(queryReq.getPersonScheduleGroupIds(), queryReq.getTaskTypes())) {
            return Collections.emptyList();
        }
        LocalDateTime startTime = queryReq.getStartTime();
        LocalDateTime dayMinTime = null;
        if (Objects.nonNull(startTime)) {
            dayMinTime = DateParseUtil.getDayMinTime(startTime);
        }

        Long userId = baseUserInfo.getUserId();

        // 特殊处理：选择我的日程时，不用查询日程分组
        List<Long> taskTypes = queryReq.getTaskTypes();
        if (CollectionUtils.isNotEmpty(taskTypes) && taskTypes.contains(personScheduleId)) {
            queryReq.setPersonScheduleGroupIds(null);
        }

        List<TaskInfo> personScheduleList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(queryReq.getPersonScheduleGroupIds())) {
            personScheduleList = getPersonScheduleList(queryReq, userId, dayMinTime);
            if (CollectionUtils.isEmpty(personScheduleList) && CollectionUtils.isEmpty(queryReq.getTaskTypes())) {
                return Collections.emptyList();
            }
        }

        List<TaskInfo> scheduleTaskList = getScheduleTaskList(queryReq, userId, dayMinTime);
        if (CollectionUtils.isEmpty(scheduleTaskList)) {
            return personScheduleList;
        } else if (CollectionUtils.isNotEmpty(personScheduleList)) {
            scheduleTaskList.addAll(personScheduleList);
        }
        return scheduleTaskList;
    }

    private List<TaskInfo> getScheduleTaskList(SelectScheduleListReq queryReq, Long userId, LocalDateTime dayMinTime) {
        boolean excludePersonSchedule = CollectionUtils.isNotEmpty(queryReq.getPersonScheduleGroupIds());
        LambdaQueryWrapper<TaskInfo> queryWrapper = null;
        LocalDateTime startTime = queryReq.getStartTime();
        if (Objects.nonNull(startTime) && startTime.equals(dayMinTime)) {
            queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, userId)
                    .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                    .eq(TaskInfo::getTagType, TagTypeEnum.SCHEDULE.getCode())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .gt(TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .ne(excludePersonSchedule, TaskInfo::getTaskTypeId, personScheduleId);
        } else {
            queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, userId)
                    .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                    .eq(TaskInfo::getTagType, TagTypeEnum.SCHEDULE.getCode())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .ge(Objects.nonNull(startTime), TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .ne(excludePersonSchedule, TaskInfo::getTaskTypeId, personScheduleId)
                    .ne(Objects.nonNull(dayMinTime), TaskInfo::getTimeoutTime, dayMinTime);
        }
        return taskInfoDao.list(queryWrapper);
    }

    private List<TaskInfo> getPersonScheduleList(SelectScheduleListReq queryReq, Long userId, LocalDateTime dayMinTime) {
        Set<Long> taskIds = getTaskIdsByPersonScheduleGroupIds(queryReq, userId);
        if (CollectionUtils.isEmpty(taskIds)) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskInfo> qw = null;
        LocalDateTime startTime = queryReq.getStartTime();
        if (Objects.nonNull(startTime) && startTime.equals(dayMinTime)) {
            qw = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, userId)
                    .in(TaskInfo::getId, taskIds)
                    .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .gt(TaskInfo::getTimeoutTime, queryReq.getStartTime())
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime());
        } else {
            qw = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, userId)
                    .in(TaskInfo::getId, taskIds)
                    .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .ge(Objects.nonNull(startTime), TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .ne(Objects.nonNull(dayMinTime), TaskInfo::getTimeoutTime, dayMinTime);
        }
        return taskInfoDao.list(qw);
    }

    @NotNull
    private List<Long> getScheduleTaskTypeIds(List<Long> taskTypes, List<TaskInfo> taskList) {
        if (CollectionUtils.isNotEmpty(taskTypes)) {
            return taskTypes;
        }

        Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskList, TaskInfo::getTaskTypeId);
        return taskTypeConfigService.getIdsByIdsAndTagType(taskTypeIds, TagTypeEnum.SCHEDULE.getCode());
    }

    private Set<Long> getTaskIdsByPersonScheduleGroupIds(SelectScheduleListReq queryReq, Long userId) {
        List<TaskInfo> taskIdEntities = taskInfoDao.lambdaQuery()
                .select(TaskInfo::getId)
                .eq(TaskInfo::getBelongUserId, userId)
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .eq(TaskInfo::getTaskTypeId, personScheduleId)
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getTimeoutTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                .list();
        List<Long> taskIdList = CollectionUtils.convertToList(taskIdEntities, TaskInfo::getId);
        return getTaskIdsByPersonScheduleGroupIds(queryReq.getPersonScheduleGroupIds(), taskIdList);
    }

    private Set<Long> getTaskIdsByPersonScheduleGroupIds(SelectSchedulePageReq queryReq, Long userId) {
        List<TaskInfo> taskIdEntities = taskInfoDao.lambdaQuery()
                .select(TaskInfo::getId)
                .eq(TaskInfo::getBelongUserId, userId)
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getTimeoutTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                .list();
        List<Long> taskIdList = CollectionUtils.convertToList(taskIdEntities, TaskInfo::getId);
        return getTaskIdsByPersonScheduleGroupIds(queryReq.getPersonScheduleGroupIds(), taskIdList);
    }

    /**
     * 获取用户日程分页
     */
    public Page<ToDoTaskResp> getAuthScheduleQueryTaskPage(SelectSchedulePageReq queryReq, BaseUserInfo baseUserInfo) {
        Set<String> keys = queryReq.getKeys();
        if (CollectionUtils.isNotEmpty(keys)) {
            setTaskTypesAndPersonscheduleGroupIds(queryReq, keys);
        } else if (ObjectUtils.allNull(queryReq.getPersonScheduleGroupIds(), queryReq.getTaskTypes())) {
            return new Page<>(queryReq.getCurPage(), queryReq.getPageSize());
        }

        PageAdapter<TaskInfo> pageAdapter = PageAdapter.of(queryReq);
        LocalDateTime startTime = queryReq.getStartTime();
        LocalDateTime dayMinTime = null;
        if (Objects.nonNull(startTime)) {
            dayMinTime = DateParseUtil.getDayMinTime(startTime);
        }
        if (CollectionUtils.isNotEmpty(queryReq.getTaskTypes())) {
            // 特殊处理：选择我的日程时，不用查询日程分组
            if (queryReq.getTaskTypes().contains(personScheduleId)) {
                queryReq.setPersonScheduleGroupIds(null);
            }
        } else if (CollectionUtils.isEmpty(queryReq.getPersonScheduleGroupIds())) {
            List<Long> taskTypeIds = getScheduleTaskTypeIds(queryReq, baseUserInfo.getUserId(), dayMinTime);

            if (CollectionUtils.isEmpty(taskTypeIds)) {
                return new Page<>(queryReq.getCurPage(), queryReq.getPageSize());
            }
            queryReq.setTaskTypes(taskTypeIds);
        }

        if (CollectionUtils.isNotEmpty(queryReq.getPersonScheduleGroupIds())) {
            Set<Long> taskIds = getTaskIdsByPersonScheduleGroupIds(queryReq, baseUserInfo.getUserId());
            if (CollectionUtils.isEmpty(taskIds) && CollectionUtils.isEmpty(queryReq.getTaskTypes())) {
                return new Page<>(queryReq.getCurPage(), queryReq.getPageSize());
            }
            queryReq.setOrTaskIds(taskIds);
        }

        LambdaQueryWrapper<TaskInfo> queryWrapper = null;
        if (Objects.nonNull(startTime) && startTime.equals(dayMinTime)) {
            queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, baseUserInfo.getUserId())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .gt(TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .orderByAsc(TaskInfo::getStartTime)
                    .orderByDesc(TaskInfo::getTimeoutTime)
                    .orderByDesc(TaskInfo::getId);
        } else {
            queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                    .eq(TaskInfo::getBelongUserId, baseUserInfo.getUserId())
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .ge(Objects.nonNull(startTime), TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .ne(Objects.nonNull(dayMinTime), TaskInfo::getTimeoutTime, dayMinTime)
                    .orderByAsc(TaskInfo::getStartTime)
                    .orderByDesc(TaskInfo::getTimeoutTime)
                    .orderByDesc(TaskInfo::getId);
        }
        if (CollectionUtils.isEmpty(queryReq.getOrTaskIds())) {
            queryWrapper.in(TaskInfo::getTaskTypeId, queryReq.getTaskTypes());
        } else {
            queryWrapper.and(queryOr -> queryOr.in(TaskInfo::getId, queryReq.getOrTaskIds())
                    .or().in(CollectionUtils.isNotEmpty(queryReq.getTaskTypes()), TaskInfo::getTaskTypeId, queryReq.getTaskTypes()));
        }

        Page<TaskInfo> taskPage = taskInfoDao.page(pageAdapter, queryWrapper);
        if (CollectionUtils.isEmpty(taskPage.getDataList())) {
            return new Page<>(queryReq.getCurPage(), queryReq.getPageSize());
        }
        DateParseUtil.processDefaultTimeToNull(taskPage.getDataList());
        Page<ToDoTaskResp> toDoTaskRespPage = new Page<>();
        toDoTaskRespPage.setPageSize(taskPage.getPageSize());
        toDoTaskRespPage.setCurPage(taskPage.getCurPage());
        toDoTaskRespPage.setPageCount(taskPage.getPageCount());
        toDoTaskRespPage.setTotalSize(taskPage.getTotalSize());
        List<ToDoTaskResp> res = new ArrayList();
        Set<Long> createdBys = CollectionUtils.convertToSet(taskPage.getDataList(), TaskInfo::getCreatedBy);
        Map<Long, String> userIdAndNameMap = userQueryFacade.getUserIdAndNameMap(createdBys);

        Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskPage.getDataList(), TaskInfo::getTaskTypeId);
        Map<Long, TaskTypeConfig> taskTypeConfigMap = taskTypeConfigFacade.getTaskTypeConfigMapByIds(taskTypeIds);

        List<Long> taskIds = taskPage.getDataList().stream()
                .filter(e -> !personScheduleId.equals(e.getTaskTypeId()))
                .map(TaskInfo::getId)
                .collect(Collectors.toList());
        List<Long> hasReadTaskIds = getHasReadTaskIds(baseUserInfo.getUserId(), taskIds);
        for (TaskInfo taskInfo : taskPage.getDataList()) {
            ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
            BeanUtils.copyProperties(taskInfo, toDoTaskResp);
            if (Objects.nonNull(taskInfo.getTaskTypeId())) {
                TaskTypeConfig configTypeNameById = taskTypeConfigService.getTaskConfigById(taskInfo.getTaskTypeId());
                toDoTaskResp.setBusinessCode(configTypeNameById.getBusinessCode());
            }
            toDoTaskResp.setTaskId(taskInfo.getId());
            toDoTaskResp.setExtraInfoDTO(JsonUtils.parseObject(taskInfo.getExtraInfo(), ExtraInfoDTO.class));
            TaskExtraInfoDTO taskExtraInfoDTO = JsonUtils.parseObject(taskInfo.getTaskExtraInfo(), TaskExtraInfoDTO.class);
            if (Objects.nonNull(taskExtraInfoDTO)) {
                toDoTaskResp.setLabelText(taskExtraInfoDTO.getLabelText());
            }
            toDoTaskResp.setCreatedByName(userIdAndNameMap.getOrDefault(toDoTaskResp.getCreatedBy(), CharSequenceUtil.EMPTY));
            TaskTypeConfig taskTypeConfig = taskTypeConfigMap.get(taskInfo.getTaskTypeId());
            if (Objects.nonNull(taskTypeConfig)) {
                toDoTaskResp.setBusinessCode(taskTypeConfig.getBusinessCode());
            }
            toDoTaskResp.setHasRead(hasReadTaskIds.contains(toDoTaskResp.getTaskId()));
            res.add(toDoTaskResp);
        }
        toDoTaskRespPage.setDataList(res);

        return toDoTaskRespPage;
    }

    private static void setTaskTypesAndPersonscheduleGroupIds(SelectScheduleListReq queryReq, Set<String> keys) {
        Map<Boolean, List<String>> keyMap = keys.stream().collect(Collectors.partitioningBy(k -> k.startsWith(TaskConstants.PERSON_SCHEDULE_GROUP_PREFIX)));
        List<String> taskTypeKeyList = keyMap.get(Boolean.FALSE);
        if (CollectionUtils.isNotEmpty(taskTypeKeyList)) {
            List<Long> taskTypeIds = taskTypeKeyList.stream()
                    .map(e -> Long.valueOf(e))
                    .collect(Collectors.toList());
            queryReq.setTaskTypes(taskTypeIds);
        }

        List<String> personScheduleGroupKeyList = keyMap.get(Boolean.TRUE);
        if (CollectionUtils.isNotEmpty(personScheduleGroupKeyList)) {
            Set<Long> personScheduleGroupIds = personScheduleGroupKeyList.stream()
                    .map(e -> Long.valueOf(e.substring(1)))
                    .collect(Collectors.toSet());
            queryReq.setPersonScheduleGroupIds(personScheduleGroupIds);
        }
    }
    private static void setTaskTypesAndPersonscheduleGroupIds(SelectSchedulePageReq queryReq, Set<String> keys) {
        Map<Boolean, List<String>> keyMap = keys.stream().collect(Collectors.partitioningBy(k -> k.startsWith(TaskConstants.PERSON_SCHEDULE_GROUP_PREFIX)));
        List<String> taskTypeKeyList = keyMap.get(Boolean.FALSE);
        if (CollectionUtils.isNotEmpty(taskTypeKeyList)) {
            List<Long> taskTypeIds = taskTypeKeyList.stream()
                    .map(e -> Long.valueOf(e))
                    .collect(Collectors.toList());
            queryReq.setTaskTypes(taskTypeIds);
        }

        List<String> personScheduleGroupKeyList = keyMap.get(Boolean.TRUE);
        if (CollectionUtils.isNotEmpty(personScheduleGroupKeyList)) {
            Set<Long> personScheduleGroupIds = personScheduleGroupKeyList.stream()
                    .map(e -> Long.valueOf(e.substring(1)))
                    .collect(Collectors.toSet());
            queryReq.setPersonScheduleGroupIds(personScheduleGroupIds);
        }
    }

    private List<Long> getScheduleTaskTypeIds(SelectSchedulePageReq queryReq, Long userId, LocalDateTime dayMinTime) {
        LambdaQueryWrapper<TaskInfo> qw = null;
        LocalDateTime startTime = queryReq.getStartTime();
        if (Objects.nonNull(startTime) && startTime.equals(dayMinTime)) {
            qw = Wrappers.<TaskInfo>lambdaQuery()
                    .select(TaskInfo::getTaskTypeId)
                    .eq(TaskInfo::getBelongUserId, userId)
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .eq(TaskInfo::getTagType, TagTypeEnum.SCHEDULE.getCode())
                    .gt(TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime());
        } else {
            qw = Wrappers.<TaskInfo>lambdaQuery()
                    .select(TaskInfo::getTaskTypeId)
                    .eq(TaskInfo::getBelongUserId, userId)
                    .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                    .eq(TaskInfo::getTagType, TagTypeEnum.SCHEDULE.getCode())
                    .ge(Objects.nonNull(startTime), TaskInfo::getTimeoutTime, startTime)
                    .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getStartTime, queryReq.getEndTime())
                    .ne(Objects.nonNull(dayMinTime), TaskInfo::getTimeoutTime, dayMinTime);
        }
        List<TaskInfo> taskList = taskInfoDao.list(qw);
        if (CollectionUtils.isEmpty(taskList)) {
            return Collections.emptyList();
        }
        return taskList.stream().map(TaskInfo::getTaskTypeId).distinct().collect(Collectors.toList());
    }

    private List<Long> getHasReadTaskIds(Long userId, List<Long> taskIds) {
        if (CollectionUtils.isEmpty(taskIds)) {
            return Collections.emptyList();
        }

        List<List<Long>> taskIdPartList = Lists.partition(taskIds, 1000);
        List<Long> resultList = Lists.newArrayList();
        for (List<Long> taskIdList : taskIdPartList) {
            List<ScheduleReadRecord> taskIdEntities = scheduleReadRecordDao.lambdaQuery()
                    .select(ScheduleReadRecord::getTaskId)
                    .eq(ScheduleReadRecord::getUserId, userId)
                    .in(ScheduleReadRecord::getTaskId, taskIdList)
                    .list();
            if (CollectionUtils.isNotEmpty(taskIdEntities)) {
                resultList.addAll(CollectionUtils.convertList(taskIdEntities, ScheduleReadRecord::getTaskId));
            }
        }
        return resultList;
    }

    private Set<Long> getTaskIdsByPersonScheduleGroupIds(Set<Long> personScheduleGroupIds, List<Long> taskIdList) {
        if (CollectionUtils.isEmpty(taskIdList)) {
            return Collections.emptySet();
        }
        SelectTaskRelationReq selectTaskRelationReq = new SelectTaskRelationReq();
        selectTaskRelationReq.setTaskIds(taskIdList);
        selectTaskRelationReq.setRelationType(TaskRelationTypeEnum.PERSON_SCHEDULE_GROUP.getCode());
        selectTaskRelationReq.setRelationIds(new ArrayList<>(personScheduleGroupIds));
        List<TaskRelationResp> taskRelationRespList = queryTaskRelationList(selectTaskRelationReq, null);
        return CollectionUtils.convertToSet(taskRelationRespList, TaskRelationResp::getTaskId);
    }

    /**
     * 获取用户未完成任务数
     */
    public Long getUnDoCount(BaseUserInfo baseUserInfo, Integer systemId) {
        return getTodoCountByBelongUserIdAndStates(baseUserInfo.getUserId(), TodoTaskConstant.PENDING_STATES, systemId);
    }

    /**
     * 分页查询任务
     *
     * @param queryReq     分页查询请求
     * @param taskAuthInfo
     * @return
     */
    public Page<TaskInfo> queryToDoTaskPage(SelectTaskPageReq queryReq, TaskAuthInfo taskAuthInfo) {
        PageAdapter<TaskInfo> pageAdapter = PageAdapter.of(queryReq);

        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .eq(Objects.nonNull(queryReq.getParentId()), TaskInfo::getParentId, queryReq.getParentId())
                .eq(Objects.nonNull(queryReq.getCreatedBy()), TaskInfo::getCreatedBy, queryReq.getCreatedBy())
                .eq(Objects.nonNull(queryReq.getBelongUserId()), TaskInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getType()), TaskInfo::getType, queryReq.getType())
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getStartTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getTimeoutTime, queryReq.getEndTime())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskTypes()), TaskInfo::getTaskTypeId, queryReq.getTaskTypes())
                .like(StringUtils.isNotEmpty(queryReq.getTitle()), TaskInfo::getTitle, queryReq.getTitle());

        PageUtilPlus.setOrderBy(queryWrapper, queryReq, TaskInfo.class);
        if (CollectionUtils.isEmpty(queryWrapper.getExpression().getOrderBy())) {
            queryWrapper.orderByDesc(TaskInfo::getId);
        }

        if (Objects.nonNull(queryReq.getState())) {
            if (CollectionUtils.isEmpty(queryReq.getStates())) {
                queryReq.setStates(new ArrayList<>());
            }
            queryReq.getStates().add(queryReq.getState());
        }
        queryWrapper
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                .eq(Objects.nonNull(queryReq.getSubStateSecondState()), TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState());

        return taskInfoDao.page(pageAdapter, queryWrapper);
    }

    public Page<TaskInfo> queryToDoTaskPageByTaskIds(SelectTaskPageReq queryReq, Set<Long> taskIds) {
        PageAdapter<TaskInfo> pageAdapter = PageAdapter.of(queryReq);

        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .in(TaskInfo::getId, taskIds);
        PageUtilPlus.setOrderBy(queryWrapper, queryReq, TaskInfo.class);
        if (CollectionUtils.isEmpty(queryWrapper.getExpression().getOrderBy())) {
            queryWrapper.orderByDesc(TaskInfo::getId);
        }

        return taskInfoDao.page(pageAdapter, queryWrapper);
    }


    public Set<Long> queryTodoTaskIds(SelectTaskPageReq queryReq, TaskAuthInfo taskAuthInfo) {
        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .select(TaskInfo::getId)
                .eq(TaskInfo::getBelongUserId, queryReq.getBelongUserId())
                .eq(Objects.nonNull(queryReq.getState()), TaskInfo::getState, queryReq.getState())
                .eq(TaskInfo::getTagType, TagTypeEnum.TODO.getCode())
                .in(CollectionUtils.isNotEmpty(queryReq.getStates()), TaskInfo::getState, queryReq.getStates())
                .eq(Objects.nonNull(queryReq.getSubStateSecondState()), TaskInfo::getSubStateSecondState, queryReq.getSubStateSecondState())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskTypes()), TaskInfo::getTaskTypeId, queryReq.getTaskTypes())
                .eq(Objects.nonNull(queryReq.getType()), TaskInfo::getType, queryReq.getType())
                .ge(Objects.nonNull(queryReq.getStartTime()), TaskInfo::getStartTime, queryReq.getStartTime())
                .le(Objects.nonNull(queryReq.getEndTime()), TaskInfo::getTimeoutTime, queryReq.getEndTime())
                .like(StringUtils.isNotEmpty(queryReq.getTitle()), TaskInfo::getTitle, queryReq.getTitle());
        List<TaskInfo> taskIdEntities = taskInfoDao.list(queryWrapper);
        if (CollectionUtils.isEmpty(taskIdEntities)) {
            return Collections.emptySet();
        }

        return taskIdEntities.stream().map(TaskInfo::getId).collect(Collectors.toSet());
    }

    private List<Long> getTaskTypeIdList(SelectTaskPageReq queryReq, List<TaskInfo> taskIdEntities) {
        List<Long> taskTypeIdList = null;
        if (CollectionUtils.isNotEmpty(queryReq.getTaskTypes())) {
//            List<TaskTypeConfig> subConfigs = taskTypeConfigService.getSubConfigs(queryReq.getTaskTypes());
//            List<Long> subConfigIdList = subConfigs.stream().map(TaskTypeConfig::getId).collect(Collectors.toList());
//            taskTypeIdList.addAll(subConfigIdList);
            return queryReq.getTaskTypes();
        } else if (Objects.nonNull(queryReq.getTagType())) {
            Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskIdEntities, TaskInfo::getTaskTypeId);
            taskTypeIdList = taskTypeConfigService.getIdsByIdsAndTagType(taskTypeIds, queryReq.getTagType());
        }
        return taskTypeIdList;
    }

    /**
     * 获取用户待办任务分页
     */
    public Page<ToDoTaskResp> getAuthTaskPage(SelectTaskPageReq queryReq, BaseUserInfo baseUserInfo) {
        TaskAuthInfo taskAuthInfo = new TaskAuthInfo();
        taskAuthInfo.setOperatorId(baseUserInfo.getUserId());
        queryReq.setBelongUserId(baseUserInfo.getUserId());
        if (SecondStateEnum.EXPIRED.getCode().equals(queryReq.getSubStateSecondState()) && CollectionUtils.isEmpty(queryReq.getStates())) {
            queryReq.setStates(Arrays.asList(WorkOrderState.TO_BE_CONFIRM.getCode(), WorkOrderState.PENDING.getCode(), WorkOrderState.DOING.getCode(), WorkOrderState.DENY.getCode()));
        }

        Set<Long> taskIds = queryTodoTaskIds(queryReq, taskAuthInfo);
        if (CollectionUtils.isEmpty(taskIds)) {
            return new Page<>(queryReq.getCurPage(), queryReq.getPageSize());
        }
        SelectTaskPageReq selectTaskPageReq = new SelectTaskPageReq();
        selectTaskPageReq.setCurPage(queryReq.getCurPage());
        selectTaskPageReq.setPageSize(queryReq.getPageSize());
        selectTaskPageReq.setSortMap(getSortMap(queryReq.getSort()));

        Page<TaskInfo> taskPage = queryToDoTaskPageByTaskIds(selectTaskPageReq, taskIds);
        Page<ToDoTaskResp> toDoTaskRespPage = new Page<>();
        toDoTaskRespPage.setPageSize(taskPage.getPageSize());
        toDoTaskRespPage.setCurPage(taskPage.getCurPage());
        toDoTaskRespPage.setPageCount(taskPage.getPageCount());
        toDoTaskRespPage.setTotalSize(taskPage.getTotalSize());

        List<TaskInfo> dataList = taskPage.getDataList();
        if (CollectionUtils.isEmpty(dataList)) {
            return toDoTaskRespPage;
        }
        DateParseUtil.processDefaultTimeToNull(dataList);
        List<ToDoTaskResp> res = new ArrayList();

        Set<Long> userIds = CollectionUtils.convertToSet(taskPage.getDataList(), TaskInfo::getCreatedBy);
        Map<Long, String> userIdAndNameMap = userQueryFacade.getUserIdAndNameMap(userIds);

        Set<Long> typeIds = CollectionUtils.convertToSet(dataList, TaskInfo::getTaskTypeId);
        List<TaskTypeConfigParentRelation> typeConfigRoots = taskTypeConfigService.getTypeConfigRoots(typeIds);
        Map<Long, TaskTypeConfig> taskTypeConfigMap = taskTypeConfigFacade.getTaskTypeConfigMapByIds(typeIds);

        for (TaskInfo taskInfo : taskPage.getDataList()) {
            ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
            BeanUtils.copyProperties(taskInfo, toDoTaskResp);
            toDoTaskResp.setOrgRootId(taskInfo.getTenantId());
            TaskTypeConfig taskTypeConfig = taskTypeConfigMap.get(taskInfo.getTaskTypeId());

            TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(toDoTaskResp.getTaskExtraInfo(), TaskExtraInfoDTO.class);
            Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);

            if (Objects.nonNull(taskTypeConfig)) {
                TaskTypeConfigDTO taskTypeConfigDTO = BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigDTO.class);
                String targetUrl = taskExtraInfoDTO.getTargetUrl();
                taskTypeConfigDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfigDTO.getUrl(), templateVariables));
                taskTypeConfigDTO.setTargetUrls(getTargetUrls(taskTypeConfigDTO.getUrl(), taskTypeConfigDTO.getUrls(), taskExtraInfoDTO));
                taskTypeConfigDTO.setExtraConfigs(taskExtraInfoDTO.getExtraConfigs());

                toDoTaskResp.setTaskTypeConfigDTO(taskTypeConfigDTO);
                toDoTaskResp.setBusinessCode(taskTypeConfigDTO.getBusinessCode());
            }

            toDoTaskResp.setTaskId(taskInfo.getId());
            TaskTypeConfigParentRelation parentRelation = typeConfigRoots.stream().filter(config -> Objects.equals(config.getSubId(), taskInfo.getTaskTypeId())).findFirst().orElse(null);
            if (Objects.nonNull(parentRelation)) {
                toDoTaskResp.setAppId(parentRelation.getAppId());
                toDoTaskResp.setTypeName(parentRelation.getName());
            }
            Integer state = toDoTaskResp.getState();
            if (FINAL_TASK_STATES.contains(state)) {
                toDoTaskResp.setSubStateSecondState(null);
            }

            String msgText = Objects.isNull(taskExtraInfoDTO) ? null : taskExtraInfoDTO.getMsgText();

            if (Objects.nonNull(toDoTaskResp.getSubStateSecondState())) {
                if (Objects.equals(toDoTaskResp.getSubStateSecondState(), SecondStateEnum.EXPIRED.getCode())) {
                    String timeoutText = Objects.isNull(taskExtraInfoDTO) ? null : taskExtraInfoDTO.getTimeoutText();
                    if (StringUtils.isNotBlank(timeoutText)) {
                        toDoTaskResp.setMessageContent(timeoutText);
                    } else {
                        toDoTaskResp.setMessageContent(String.format(ToDoContentConstant.TO_DO_OVERTIME, toDoTaskResp.getTitle()));
                    }
                }
            } else if (Objects.equals(state, WorkOrderState.PENDING.getCode()) || Objects.equals(state, WorkOrderState.TO_BE_CONFIRM.getCode()) || Objects.equals(state, WorkOrderState.DOING.getCode())) {
                String userName = userIdAndNameMap.getOrDefault(toDoTaskResp.getCreatedBy(), CharSequenceUtil.EMPTY);

                if (StringUtils.isNotBlank(msgText)) {
                    toDoTaskResp.setMessageContent(msgText);
                } else {
                    toDoTaskResp.setMessageContent(String.format(ToDoContentConstant.TO_DO_PENDING, userName, toDoTaskResp.getTitle()));
                }
            } else if (Objects.equals(state, WorkOrderState.FINISHED.getCode())) {
                String userName = userIdAndNameMap.getOrDefault(toDoTaskResp.getCreatedBy(), CharSequenceUtil.EMPTY);
                if (StringUtils.isNotBlank(msgText)) {
                    toDoTaskResp.setMessageContent(msgText);
                } else {
                    toDoTaskResp.setMessageContent(String.format(ToDoContentConstant.TO_DO_FINISHED, userName, toDoTaskResp.getTitle()));
                }
            } else if (Objects.equals(state, WorkOrderState.INVALID.getCode())) {
                String userName = userIdAndNameMap.getOrDefault(toDoTaskResp.getCreatedBy(), CharSequenceUtil.EMPTY);
                if (StringUtils.isNotBlank(msgText)) {
                    toDoTaskResp.setMessageContent(msgText);
                } else {
                    toDoTaskResp.setMessageContent(String.format(ToDoContentConstant.TO_DO_INVALID, toDoTaskResp.getTitle()));
                }
            }

            String msgTitle = Objects.isNull(taskExtraInfoDTO) ? null : taskExtraInfoDTO.getMsgTitle();
            toDoTaskResp.setMessageTitle(msgTitle);

            res.add(toDoTaskResp);
        }

        toDoTaskRespPage.setDataList(res);
        return toDoTaskRespPage;
    }

    public List<UrlDTO> getTargetUrls(Long taskTypeId, String taskExtraInfo) {
        TaskTypeConfig taskTypeConfig = taskTypeConfigService.getTaskConfigById(taskTypeId);

        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO)) {
            taskExtraInfoDTO = new TaskExtraInfoDTO();
        }
        Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);

        if (Objects.nonNull(taskTypeConfig)) {
            String targetUrl = taskExtraInfoDTO.getTargetUrl();
            taskExtraInfoDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfig.getUrl(), templateVariables));
            taskExtraInfoDTO.setTargetUrls(getTargetUrls(taskTypeConfig.getUrl(), taskTypeConfig.getUrls(), taskExtraInfoDTO));
        }
        return taskExtraInfoDTO.getTargetUrls();
    }

    public String getTodoTitle(String msgTitle, Long taskTypeId) {
        if (org.apache.commons.lang.StringUtils.isNotBlank(msgTitle)) {
            return msgTitle;
        }

        // 获取应用名称
        List<TaskTypeConfigParentRelation> typeConfigRoots = taskTypeConfigService.getTypeConfigRoots(Collections.singleton(taskTypeId));
        if (CollectionUtils.isEmpty(typeConfigRoots)) {
            return null;
        }
        return typeConfigRoots.stream()
                .filter(config -> Objects.equals(config.getSubId(), taskTypeId))
                .findFirst()
                .map(TaskTypeConfigParentRelation::getName)
                .orElse(null);
    }

    public String getTodoText(String msgText, Long userId, String taskTitle) {
        if (org.apache.commons.lang.StringUtils.isNotBlank(msgText)) {
            return msgText;
        } else {
            CommonUserInfo commonUserInfo = userQueryFacade.selectUserInfoById(userId);
            String userName = commonUserInfo.getUsername();
            return String.format(ToDoContentConstant.TO_DO_PENDING, userName, taskTitle);
        }
    }

    @Nullable
    private Map<String, SortedPageRequest.Direction> getSortMap(String sort) {
        Map<String, SortedPageRequest.Direction> sortMap = PageUtilPlus.getSortMapBySort(sort);
        if (CollectionUtils.isEmpty(sortMap)) {
            return sortMap;
        }

        SortedPageRequest.Direction direction = sortMap.values().iterator().next();
        sortMap.put("id", direction);
        return sortMap;
    }

    private Map<String, String> getParamsMap(TaskExtraInfoDTO taskExtraInfoDTO) {
        if (Objects.isNull(taskExtraInfoDTO)) {
            return Collections.emptyMap();
        }
        return CollectionUtils.toMap(taskExtraInfoDTO.getUrlContentDTOList(), UrlContentDTO::getKey, UrlContentDTO::getValue);
    }

    private String getTargetUrl(String url, Map<String, String> templateVariables) {
        if (CollectionUtils.isEmpty(templateVariables)) {
            return url;
        }
        return TemplateUtils.parseTemplateContent(url, templateVariables);
    }

    private List<UrlDTO> getTargetUrls(String defaultUrl, String urls, TaskExtraInfoDTO taskExtraInfoDTO) {
        List<UrlDTO> targetUrls = taskExtraInfoDTO.getTargetUrls();
        String targetUrl = taskExtraInfoDTO.getTargetUrl();
        if (CollectionUtils.isEmpty(targetUrls) && StringUtils.isBlank(targetUrl)) {
            List<UrlDTO> urlDTOS = JsonUtils.parseList(urls, UrlDTO.class);
            if (Objects.isNull(urlDTOS)) {
                urlDTOS = Lists.newArrayList();
            }

            if (StringUtils.isNotBlank(defaultUrl)) {
                boolean hasDefaultUrlType = urlDTOS.stream().anyMatch(urlDTO -> UrlTypeEnum.DEFAULT.getCode().equals(urlDTO.getType()));
                if (!hasDefaultUrlType) {
                    UrlDTO defaultUrlDTO = new UrlDTO();
                    defaultUrlDTO.setType(UrlTypeEnum.DEFAULT.getCode());
                    defaultUrlDTO.setUrl(defaultUrl);
                    urlDTOS.add(defaultUrlDTO);
                }
            }

            Map<String, String> templateVariables = CollectionUtils.toMap(taskExtraInfoDTO.getUrlContentDTOList(), UrlContentDTO::getKey, UrlContentDTO::getValue);
            if (CollectionUtils.isNotEmpty(urlDTOS) && !templateVariables.isEmpty()) {
                for (UrlDTO urlDTO : urlDTOS) {
                    String originUrl = urlDTO.getUrl();
                    urlDTO.setUrl(getTargetUrl(originUrl, templateVariables));
                }
            }
            return urlDTOS;
        }

        if (CollectionUtils.isEmpty(targetUrls)) {
            targetUrls = Lists.newArrayList();
        }
        if (StringUtils.isNotBlank(targetUrl)) {
            boolean hasDefaultUrlType = targetUrls.stream().anyMatch(urlDTO -> UrlTypeEnum.DEFAULT.getCode().equals(urlDTO.getType()));
            if (!hasDefaultUrlType) {
                UrlDTO defaultUrlDTO = new UrlDTO();
                defaultUrlDTO.setType(UrlTypeEnum.DEFAULT.getCode());
                defaultUrlDTO.setUrl(targetUrl);
                targetUrls.add(defaultUrlDTO);
            }
        }
        return targetUrls;
    }

    public PersonScheduleResp getScheduleInfo(Long taskId, BaseUserInfo baseUserInfo) {
        TaskInfo taskInfo = Asserts.notNullAndReturn(taskInfoDao.getById(taskId), "该日程不存在");
        Asserts.isFalse(INVALID_SCHEDULE_STATES.contains(taskInfo.getState()), "该日程不存在");

        return getScheduleInfo(taskInfo, taskId, baseUserInfo);
    }

    public PersonScheduleResp getScheduleInfoV1(Long taskId, BaseUserInfo baseUserInfo) {
        TaskInfo taskInfo = taskInfoDao.getById(taskId);
        if (Objects.isNull(taskInfo)) {
            return null;
        }

        if (INVALID_SCHEDULE_STATES.contains(taskInfo.getState())) {
            return null;
        }

        return getScheduleInfo(taskInfo, taskId, baseUserInfo);
    }

    public PersonScheduleResp getScheduleInfo(TaskInfo taskInfo, Long taskId, BaseUserInfo baseUserInfo) {
        DateParseUtil.processDefaultTimeToNull(taskInfo);
        PersonScheduleResp scheduleResp = ConvertUtils.sourceToTarget(taskInfo, PersonScheduleResp.class);
        scheduleResp.setOrgRootId(taskInfo.getTenantId());
        scheduleResp.setOrgRootName(orgFacade.getOrgName(scheduleResp.getOrgRootId()));

        scheduleResp.setExtraInfo(JSON.parseObject(taskInfo.getExtraInfo(), ExtraInfoDTO.class));
        TaskExtraInfoDTO taskExtraInfoDTO = JsonUtils.parseObject(taskInfo.getTaskExtraInfo(), TaskExtraInfoDTO.class);
        if (Objects.nonNull(taskExtraInfoDTO)) {
            scheduleResp.setLabelText(taskExtraInfoDTO.getLabelText());
        }
        TaskTypeConfig taskTypeConfig = taskTypeConfigService.getTaskConfigById(taskInfo.getTaskTypeId());
//        if (Objects.nonNull(config)) {
//            scheduleResp.setTypeName(config.getName());
//            scheduleResp.setBusinessCode(config.getBusinessCode());
//        }

        if (Objects.nonNull(taskTypeConfig)) {
            Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);
            String targetUrl = taskExtraInfoDTO.getTargetUrl();

            TaskTypeConfigDTO taskTypeConfigDTO = BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigDTO.class);
            taskTypeConfigDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfigDTO.getUrl(), templateVariables));
            taskTypeConfigDTO.setTargetUrls(getTargetUrls(taskTypeConfigDTO.getUrl(), taskTypeConfigDTO.getUrls(), taskExtraInfoDTO));
            scheduleResp.setTaskTypeConfigDTO(taskTypeConfigDTO);
            scheduleResp.setAppId(taskTypeConfig.getAppId());
            scheduleResp.setTypeName(taskTypeConfig.getName());
            scheduleResp.setBusinessCode(taskTypeConfigDTO.getBusinessCode());
        }

        if (FINAL_TASK_STATES.contains(scheduleResp.getState())) {
            scheduleResp.setSubStateSecondState(null);
        }

        setHasRead(taskId, baseUserInfo, taskInfo, scheduleResp);
        return scheduleResp;
    }

    private TaskTypeConfigDTO getConfigDTO(TaskTypeConfig taskTypeConfig, String taskExtraInfo) {
        if (Objects.isNull(taskTypeConfig) || StringUtils.isBlank(taskExtraInfo)) {
            return null;
        }

        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);
        String targetUrl = taskExtraInfoDTO.getTargetUrl();

        TaskTypeConfigDTO taskTypeConfigDTO = BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigDTO.class);
        taskTypeConfigDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfigDTO.getUrl(), templateVariables));
        taskTypeConfigDTO.setTargetUrls(getTargetUrls(taskTypeConfigDTO.getUrl(), taskTypeConfigDTO.getUrls(), taskExtraInfoDTO));

        return taskTypeConfigDTO;
    }

    private void setHasRead(Long taskId, BaseUserInfo baseUserInfo, TaskInfo taskInfo, PersonScheduleResp scheduleResp) {
        if (personScheduleId.equals(taskInfo.getTaskTypeId()) || Objects.isNull(baseUserInfo)) {
            return;
        }
        ScheduleReadRecord scheduleReadRecord = scheduleReadRecordDao.lambdaQuery()
                .select(ScheduleReadRecord::getId)
                .eq(ScheduleReadRecord::getUserId, baseUserInfo.getUserId())
                .eq(ScheduleReadRecord::getTaskId, taskId)
                .last("LIMIT 1")
                .one();
        scheduleResp.setHasRead(Objects.nonNull(scheduleReadRecord));
    }

    public List<SelectTaskResp> queryTaskListByIds(List<Long> taskIds, TaskAuthInfo taskAuthInfo) {
        List<TaskInfo> byIds = taskInfoDao.getByIds(taskIds);
        List<Long> collect = byIds.stream().map(TaskInfo::getTenantId).collect(Collectors.toList());
        Asserts.isTrue(collect.stream().allMatch(id -> Objects.equals(id, taskAuthInfo.getOrgRootId())), "非租户用户，无法查看");
        DateParseUtil.processDefaultTimeToNull(byIds);
        return SelectTaskConvert.INSTANCE.toDTOs(byIds);
    }

    public boolean existParentTask(Long taskId, Long parentId) {
        if (parentId > 0) {
            return true;
        }

        if (Objects.isNull(taskId)) {
            return false;
        }

        return taskInfoDao.lambdaQuery()
                .eq(TaskInfo::getParentId, taskId)
                .exists();
    }

    public TaskInfo getTaskInfo(Long taskId) {
        return taskInfoDao.getById(taskId);
    }

    public List<TaskInfo> getChildTaskListByParentId(Long parentId) {
        return taskInfoDao.lambdaQuery()
                .eq(TaskInfo::getParentId, parentId)
                .list();
    }

    public List<TaskInfo> getTaskListByParentPathPrefix(String parentPathPrefix) {
        return taskInfoDao.lambdaQuery()
                .likeRight(TaskInfo::getParentPath, parentPathPrefix)
                .list();
    }

    public List<TaskInfo> getTaskListByParentPath(String parentPath) {
        return taskInfoDao.lambdaQuery()
                .eq(TaskInfo::getParentPath, parentPath)
                .list();
    }

    public List<TaskInfo> getTaskStatesByIds(List<Long> taskIds) {
        if (CollectionUtils.isEmpty(taskIds)) {
            return Collections.emptyList();
        }
        return taskInfoDao.lambdaQuery()
                .in(TaskInfo::getId, taskIds)
                .select(TaskInfo::getId, TaskInfo::getState)
                .list();
    }

    public SelectTaskResp queryTaskById(Long taskId, TaskAuthInfo taskAuthInfo) {
        TaskInfo taskInfo = getTaskInfo(taskId);
        if (Objects.isNull(taskInfo)) {
            return null;
        }

        DateParseUtil.processDefaultTimeToNull(taskInfo);
        Asserts.isTrue(Objects.equals(taskInfo.getTenantId(), taskAuthInfo.getOrgRootId()), "非租户用户，无法查看");
        return SelectTaskConvert.INSTANCE.toDTO(taskInfo);
    }

    public SelectTaskResp queryTaskByIdWithOutAuth(Long taskId) {
        TaskInfo taskInfo = getTaskInfo(taskId);
        if (Objects.isNull(taskInfo)) {
            return null;
        }

        DateParseUtil.processDefaultTimeToNull(taskInfo);
        SelectTaskResp selectTaskResp = SelectTaskConvert.INSTANCE.toDTO(taskInfo);
        if (Objects.isNull(selectTaskResp)) {
            return null;
        }

        TaskTypeConfig taskTypeConfig = taskTypeConfigFacade.getTaskExtraInfo(taskInfo.getTaskTypeId());
        if (Objects.nonNull(taskTypeConfig)) {
            ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
            BeanUtils.copyProperties(taskInfo, toDoTaskResp);

            TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(toDoTaskResp.getTaskExtraInfo(), TaskExtraInfoDTO.class);
            Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);

            TaskTypeConfigDTO taskTypeConfigDTO = BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigDTO.class);
            String targetUrl = taskExtraInfoDTO.getTargetUrl();
            taskTypeConfigDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfigDTO.getUrl(), templateVariables));
            taskTypeConfigDTO.setTargetUrls(getTargetUrls(taskTypeConfigDTO.getUrl(), taskTypeConfigDTO.getUrls(), taskExtraInfoDTO));
            toDoTaskResp.setTaskTypeConfigDTO(taskTypeConfigDTO);
            toDoTaskResp.setBusinessCode(taskTypeConfigDTO.getBusinessCode());

            selectTaskResp.setTaskTypeConfigDTO(taskTypeConfigDTO);
        }


        return selectTaskResp;
    }

    public List<TaskCompleteProgressResp> queryTaskCompleteProgress(List<Long> taskIds, TaskAuthInfo taskAuthInfo) {
        List<TaskCompleteProgressResp> resultList = Lists.newArrayList();
        for (Long taskId : taskIds) {
            List<TaskInfo> taskInfoList = taskInfoDao.getWorkOrderByParentId(taskId);
            long finishChildTaskNum = taskInfoList.stream().filter(e -> Objects.equals(WorkOrderState.FINISHED.getCode(), e.getState())).count();
            long totalChildTaskNum = taskInfoList.stream().filter(e -> !Objects.equals(WorkOrderState.REVOKE.getCode(), e.getState())).count();

            TaskCompleteProgressResp taskCompleteProgressResp = new TaskCompleteProgressResp();
            taskCompleteProgressResp.setTaskId(taskId);
            taskCompleteProgressResp.setCompletedTaskNum(finishChildTaskNum);
            taskCompleteProgressResp.setTotalTaskNum(totalChildTaskNum);
            resultList.add(taskCompleteProgressResp);
        }
        return resultList;
    }

    /**
     * 行事历需求：根据任务ID列表获取任务参与人（任务创建人、任务执行人、任务审批人、任务协作人）数
     *
     * @param taskIds
     * @param taskAuthInfo
     * @return
     */
    public List<TaskParticipantNumResp> queryTaskParticipantNumForCalendar(List<Long> taskIds, TaskAuthInfo taskAuthInfo) {
        List<TaskParticipantNumResp> resultList = Lists.newArrayList();

        for (Long taskId : taskIds) {
            List<TaskInfo> taskList = Lists.newArrayList();
            // 添加关联的任务
            addRelationTask(taskId, taskList);

            Set<Long> participantIds = getParticipantIds(taskList);

            List<TaskInfo> childTaskList = getChildTaskListByParentId(taskId);
            if (CollectionUtils.isNotEmpty(childTaskList)) {
                for (TaskInfo taskInfo : childTaskList) {
                    String extraInfo = taskInfo.getExtraInfo();
                    Map<String, Object> extraMap = JsonUtils.parse(extraInfo);
                    List<Long> belongUserIds = (List<Long>) extraMap.get("belongUserIds");
                    if (Objects.nonNull(belongUserIds)) {
                        participantIds.addAll(belongUserIds);
                    }
                }
            }

            TaskParticipantNumResp taskParticipantNumResp = new TaskParticipantNumResp();
            taskParticipantNumResp.setTaskId(taskId);
            taskParticipantNumResp.setParticipantNum(participantIds.size());
            resultList.add(taskParticipantNumResp);
        }

        return resultList;
    }

    private Set<Long> getParticipantIds(List<TaskInfo> taskList) {
        Set<Long> participantIds = Sets.newHashSet();
        for (TaskInfo taskInfo : taskList) {
            Long belongUserId = taskInfo.getBelongUserId();
            if (Objects.nonNull(belongUserId) && belongUserId > 0) {
                participantIds.add(belongUserId);
            }
        }
        return participantIds;
    }

    private void addRelationTask(Long taskId, List<TaskInfo> taskList) {
        List<TaskRelation> coordinationTaskRelations = taskRelationDao.queryByTaskIdAndRelationType(taskId, 1);
        if (CollectionUtils.isEmpty(coordinationTaskRelations)) {
            return;
        }

        if (CollectionUtils.isNotEmpty(coordinationTaskRelations)) {
            List<Long> coordinationTaskIds = CollectionUtils.convertToList(coordinationTaskRelations, TaskRelation::getRelationId);
            List<TaskInfo> coordinationTaskList = taskInfoDao.getByIds(coordinationTaskIds);
            if (CollectionUtils.isNotEmpty(coordinationTaskList)) {
                taskList.addAll(coordinationTaskList);
            }
        }
    }

    public List<TaskRelationResp> queryTaskRelationList(SelectTaskRelationReq queryReq, TaskAuthInfo taskAuthInfo) {
        if (CollectionUtil.isAnyNotNullAndEmpty(queryReq.getTaskIds(), queryReq.getRelationIds(), queryReq.getRelationTypes())) {
            return Collections.emptyList();
        }

        LambdaQueryWrapper<TaskRelation> queryWrapper = Wrappers.<TaskRelation>lambdaQuery()
                .eq(Objects.nonNull(queryReq.getTaskId()), TaskRelation::getTaskId, queryReq.getTaskId())
                .eq(Objects.nonNull(queryReq.getRelationId()), TaskRelation::getRelationId, queryReq.getRelationId())
                .in(CollectionUtils.isNotEmpty(queryReq.getTaskIds()), TaskRelation::getTaskId, queryReq.getTaskIds())
                .in(CollectionUtils.isNotEmpty(queryReq.getRelationIds()), TaskRelation::getRelationId, queryReq.getRelationIds())
                .eq(Objects.nonNull(queryReq.getRelationType()), TaskRelation::getRelationType, queryReq.getRelationType())
                .in(CollectionUtils.isNotEmpty(queryReq.getRelationTypes()), TaskRelation::getRelationType, queryReq.getRelationTypes());
        List<TaskRelation> taskRelationList = taskRelationDao.list(queryWrapper);
        return SelectTaskRelationConvert.INSTANCE.toDTOs(taskRelationList);
    }

    public List<SelectTaskResp> queryChildren(Long taskId, TaskAuthInfo taskAuthInfo) {
        TaskInfo taskInfo = Asserts.notNullAndReturn(getTaskInfo(taskId), "该任务不存在");
        String parentPath = taskInfo.getParentPath();
        String parentPathPrefix = parentPath + taskId + "-";
        List<TaskInfo> taskList = getTaskListByParentPathPrefix(parentPathPrefix);
        DateParseUtil.processDefaultTimeToNull(taskList);
        return SelectTaskConvert.INSTANCE.toDTOs(taskList);
    }

    public ScheduledDateListResp getScheduledDateList(SelectScheduleListReq queryReq, BaseUserInfo baseUserInfo) {
        List<TaskInfo> taskList = getScheduleTaskList(queryReq, baseUserInfo);

        Set<LocalDate> allDateList = getDateList(queryReq, taskList);
        List<TaskInfo> pendingTaskList = taskList.stream()
                .filter(t -> WorkOrderState.PENDING.getCode().equals(t.getState()))
                .collect(Collectors.toList());
        Set<LocalDate> pendingDateList = getDateList(queryReq, pendingTaskList);

        ScheduledDateListResp resultResp = new ScheduledDateListResp();
        resultResp.setAllDateList(allDateList);
        resultResp.setPendingDateList(pendingDateList);
        return resultResp;
    }

    private Set<LocalDate> getDateList(SelectScheduleListReq queryReq, List<TaskInfo> taskList) {
        // 1、获取开始日期 + 结束日期 列表，可以确定这些日期都展示蓝点
        Set<LocalDate> allDateList = taskList.stream()
                .map(TaskInfo::getStartTime)
                .map(LocalDateTimeUtil::ofDate).collect(Collectors.toSet());
        Set<LocalDate> allEndDateList = taskList.stream()
                .filter(e -> !e.getTimeoutTime().toLocalTime().equals(LocalTime.MIN))
                .map(TaskInfo::getTimeoutTime)
                .map(LocalDateTimeUtil::ofDate).collect(Collectors.toSet());
        allDateList.addAll(allEndDateList);

        // 2、获取时间日期范围列表
        Set<LocalDate> betweenLocalDateList = Date2Util.getBetweenLocalDateList(queryReq.getStartTime(), queryReq.getEndTime());

        // 3、获取可能没有蓝点的日期列表
        Collection<LocalDate> subtractDateList = org.apache.commons.collections4.CollectionUtils.subtract(betweenLocalDateList, allDateList);
        if (CollectionUtils.isEmpty(subtractDateList)) {
            return allDateList;
        }

        // 4、循环遍历可能没有蓝点的日期列表，如果该日期在开始日期与结束日期范围之内，则展示蓝点
        for (LocalDate subtractDate : subtractDateList) {
            LocalDateTime currentDateTime = subtractDate.atStartOfDay();
            boolean hasShow = taskList.stream().anyMatch(t -> currentDateTime.compareTo(t.getStartTime()) > 0 && currentDateTime.compareTo(t.getTimeoutTime()) < 0);
            if (hasShow) {
                allDateList.add(subtractDate);
            }
        }
        return allDateList;
    }

    public ScheduleStatisticsResp getAuthScheduleQueryStaticstics(SelectScheduleListReq queryReq, BaseUserInfo baseUserInfo) {
        List<TaskInfo> taskList = getScheduleTaskList(queryReq, baseUserInfo);

        ScheduleStatisticsResp scheduleStatisticsResp = new ScheduleStatisticsResp();
        scheduleStatisticsResp.setStartTime(queryReq.getStartTime());
        scheduleStatisticsResp.setEndTime(queryReq.getEndTime());
        scheduleStatisticsResp.setTotalTaskNum(Long.valueOf(taskList.size() + ""));
        long completedTaskNum = taskList.stream().filter(t -> WorkOrderState.FINISHED.getCode().equals(t.getState())).count();
        scheduleStatisticsResp.setCompletedTaskNum(completedTaskNum);
        long timeoutTaskNum = taskList.stream()
                .filter(t -> !WorkOrderState.FINISHED.getCode().equals(t.getState()))
                .filter(t -> SecondStateEnum.EXPIRED.getCode().equals(t.getSubStateSecondState())).count();
        scheduleStatisticsResp.setTimeoutTaskNum(timeoutTaskNum);
        return scheduleStatisticsResp;
    }

    public Integer getScheduleCount(BaseUserInfo baseUserInfo, Integer systemId) {
        LocalDateTime nowTime = LocalDateTime.now();
        LocalDateTime startTime = LocalDateTimeUtil.beginOfDay(nowTime);
        LocalDateTime endTime = startTime.withHour(23).withMinute(59).withSecond(59);

        LambdaQueryWrapper<TaskInfo> queryWrapper = Wrappers.<TaskInfo>lambdaQuery()
                .select(TaskInfo::getId, TaskInfo::getTaskTypeId)
                .eq(TaskInfo::getBelongUserId, baseUserInfo.getUserId())
                .eq(TaskInfo::getState, WorkOrderState.PENDING.getCode())
                .gt(TaskInfo::getTimeoutTime, startTime)
                .le(TaskInfo::getStartTime, endTime)
                .eq(Objects.nonNull(systemId), TaskInfo::getSystemId, systemId);
        List<TaskInfo> taskIdAndTaskTypeIdEntities = taskInfoDao.list(queryWrapper);
        if (CollectionUtils.isEmpty(taskIdAndTaskTypeIdEntities)) {
            return 0;
        }

        Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskIdAndTaskTypeIdEntities, TaskInfo::getTaskTypeId);
        List<Long> scheduleTaskTypeIds = taskTypeConfigService.getIdsByIdsAndTagType(taskTypeIds, TagTypeEnum.SCHEDULE.getCode());
        List<Long> scheduleTaskIds = taskIdAndTaskTypeIdEntities.stream()
                .filter(e -> scheduleTaskTypeIds.contains(e.getTaskTypeId()))
                .map(TaskInfo::getId)
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(scheduleTaskIds)) {
            return 0;
        }

        List<Long> hasReadTaskIds = getHasReadTaskIds(baseUserInfo.getUserId(), scheduleTaskIds);
        if (CollectionUtils.isNotEmpty(hasReadTaskIds)) {
            scheduleTaskIds.removeAll(hasReadTaskIds);
        }

        return scheduleTaskIds.size();
    }

    public List<Long> getTaskTypeIdsByBelongUserIdAndTaskTypeIds(Long belongUserId, List<Long> taskTypeIds) {
        if (CollectionUtils.isEmpty(taskTypeIds)) {
            return Collections.emptyList();
        }
        List<Long> taskTypeIdList = taskMapper.getTaskTypeIdsByBelongUserIdAndTaskTypeIds(belongUserId, taskTypeIds);
        return taskTypeIdList.stream().distinct().collect(Collectors.toList());
    }

    public Long getTodoCountByBelongUserIdAndStates(Long belongUserId, List<Integer> states, Integer systemId) {
        List<Long> taskTypeIdList = taskMapper.getTaskTypeIdsByBelongUserIdAndStates(belongUserId, states, systemId);
        if (CollectionUtils.isEmpty(taskTypeIdList)) {
            return 0L;
        }
        Set<Long> taskTypeIds = CollectionUtils.convertToSet(taskTypeIdList, Function.identity());
        List<Long> taskTypeConfigIds = taskTypeConfigService.getIdsByIdsAndTagType(taskTypeIds, TagTypeEnum.TODO.getCode());
        if (CollectionUtils.isEmpty(taskTypeConfigIds)) {
            return 0L;
        }
        return taskTypeIdList.stream().filter(e -> taskTypeConfigIds.contains(e)).count();
    }

    public SelectTaskProcessResp queryProcessById(Long id, TaskAuthInfo taskAuthInfo) {
        TaskProcess process = taskProcessDao.getById(id);
        return SelectTaskProcessConvert.INSTANCE.toDTO(process);
    }

    public List<SelectTaskProcessResp> queryLatestTaskProcessList(SelectLatestTaskProcessListReq queryReq, TaskAuthInfo taskAuthInfo) {
        QueryWrapper<TaskProcess> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("max(id) as id")
                .in("workorder_id", queryReq.getTaskIds())
                .groupBy("workorder_id");
        List<Long> processIdList = CollectionUtils.convertList(taskProcessDao.list(queryWrapper), TaskProcess::getId);
        if (CollectionUtils.isEmpty(processIdList)) {
            return Collections.emptyList();
        }
        List<TaskProcess> processList = taskProcessDao.listByIds(processIdList);
        return SelectTaskProcessConvert.INSTANCE.toDTOs(processList);
    }

    public Long queryUnprocessedNum(Long userId, Integer type) {
        if (Objects.isNull(userId) || Objects.isNull(type)) {
            return 0L;
        }

        Long unprocessedNum = queryUnprocessedCacheNum(userId, type);
        if (Objects.isNull(unprocessedNum) || unprocessedNum < 0L) {
            unprocessedNum = setUnprocessedCacheNum(userId, type);
        }

        return unprocessedNum;
    }

    public Long queryUnprocessedCacheNum(Long userId, Integer type) {
        if (Objects.isNull(userId) || Objects.isNull(type)) {
            return 0L;
        }

        try {
            String requestKey = RedisTagType.getTagTypeKey(userId, type);
            String field = RedisTagType.getTagField(type);
            Object unprocessedNum = CacheLettuceUtils.hget(requestKey, field);
            if (Objects.nonNull(unprocessedNum)) {
                return Long.valueOf(unprocessedNum.toString());
            }
        } catch (Exception ex) {
            log.error("queryUnprocessedCacheNum#redis get error", ex);
        }

        return -1L;
    }

    public Long setUnprocessedCacheNum(Long userId, Integer type) {
        if (Objects.isNull(userId) || Objects.isNull(type)) {
            return 0L;
        }

        Long unprocessedNum = 0L;

        try {
            String requestKey = RedisTagType.getTagTypeKey(userId, type);
            String field = RedisTagType.getTagField(type);

            BaseUserInfo baseUserInfo = new BaseUserInfo();
            baseUserInfo.setUserId(userId);

            if (Objects.equals(type, TagTypeEnum.TODO.getCode())) {
                unprocessedNum = getUnDoCount(baseUserInfo,null);
            } else if (Objects.equals(type, TagTypeEnum.SCHEDULE.getCode())) {
                unprocessedNum = Long.valueOf(getScheduleCount(baseUserInfo,null));
            }

            cacheService.setCacheNum(requestKey, field, unprocessedNum);
        } catch (Exception ex) {
            log.error("queryUnprocessedCacheNum#redis set error", ex);
        }

        return unprocessedNum;
    }

    public List<UrlDTO> getUrlDTOList(TaskInfo taskInfo) {
        if (Objects.isNull(taskInfo)) {
            return Collections.emptyList();
        }


        TaskTypeConfig taskTypeConfig = taskTypeConfigFacade.getTaskExtraInfo(taskInfo.getTaskTypeId());
        if (Objects.nonNull(taskTypeConfig)) {
            ToDoTaskResp toDoTaskResp = new ToDoTaskResp();
            BeanUtils.copyProperties(taskInfo, toDoTaskResp);

            TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(toDoTaskResp.getTaskExtraInfo(), TaskExtraInfoDTO.class);
            Map<String, String> templateVariables = getParamsMap(taskExtraInfoDTO);

            TaskTypeConfigDTO taskTypeConfigDTO = BeanUtil.copyProperties(taskTypeConfig, TaskTypeConfigDTO.class);
            String targetUrl = taskExtraInfoDTO.getTargetUrl();
            taskTypeConfigDTO.setTargetUrl(StringUtils.isNotBlank(targetUrl) ? targetUrl : getTargetUrl(taskTypeConfigDTO.getUrl(), templateVariables));
            return getTargetUrls(taskTypeConfigDTO.getUrl(), taskTypeConfigDTO.getUrls(), taskExtraInfoDTO);
        }

        return Collections.emptyList();
    }

    public Long getTaskIdByBizId(Long systemId, Long orgRootId, String bizId) {
        return taskInfoDao.lambdaQuery()
                .eq(TaskInfo::getSystemId, systemId)
                .eq(TaskInfo::getBizId, bizId)
                .eq(TaskInfo::getTenantId, orgRootId)
                .select(TaskInfo::getId)
                .last("limit 1")
                .oneOpt()
                .map(TaskInfo::getId).orElse(null);
    }

    public List<Long> queryTaskIds(SelectTaskListReq queryReq, TaskAuthInfo taskAuthInfo) {
        List<SelectTaskResp> selectTaskRespList = queryTaskList(queryReq, taskAuthInfo);
        if (CollectionUtils.isEmpty(selectTaskRespList)) {
            return Collections.emptyList();
        }
        return CollectionUtils.convertList(selectTaskRespList, SelectTaskResp::getTaskId);
    }
}
