package cn.strong.letao.work.task.facade;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.model.request.task.ExtraInfoDTO;
import cn.strong.letao.work.order.model.request.task.GetScheduleListReq;
import cn.strong.letao.work.order.model.request.task.SelectScheduleListReq;
import cn.strong.letao.work.order.model.response.ScheduleInfosResp;
import cn.strong.letao.work.order.model.response.ScheduleListResp;
import cn.strong.letao.work.order.model.response.task.PersonScheduleResp;
import cn.strong.letao.work.order.model.response.task.ScheduledDateListResp;
import cn.strong.letao.work.order.model.response.task.ToDoTaskResp;
import cn.strong.letao.work.task.config.LekeScheduleConfigProperties;
import cn.strong.model.auth.BaseUserInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Classname LekeScheduleFacade
 * @Description 日程接口---产品曾凤英
 * @Date 2025/7/28 16:57
 * @Created by Liangjie
 */
@EnableConfigurationProperties(LekeScheduleConfigProperties.class)
@Component
@Slf4j
public class LekeScheduleFacade {

    @Resource
    private TaskQueryFacade taskQueryFacade;

    @Resource
    private LessonScheduleFacade lessonScheduleFacade;

    @Resource
    private LekeScheduleConfigProperties lekeScheduleConfigProperties;

    /**
     * 获取日程详情
     * @param id 日程id
     * @return 日程详情
     */
    public ToDoTaskResp getToDoTask(Long id, Long roleId) {
        if (id < 0L) {
            return getScheduleByCourseSingleId(-id, roleId);
        } else {
            return getScheduleDetail(id);
        }
    }

    private ToDoTaskResp getScheduleDetail(Long id) {
        PersonScheduleResp scheduleInfo = taskQueryFacade.getScheduleInfo(id, null);
        ToDoTaskResp taskResp = BeanUtil.copyProperties(scheduleInfo, ToDoTaskResp.class);
        taskResp.setTaskId(id);
        taskResp.setExtraInfoDTO(scheduleInfo.getExtraInfo());
        if (WorkOrderState.PENDING.getCode().equals(taskResp.getState()) && LocalDateTime.now().isAfter(taskResp.getTimeoutTime())) {
            taskResp.setState(WorkOrderState.FINISHED.getCode());
        }
        Map<String, Integer> appIdAndTypeMap = lekeScheduleConfigProperties.getAppIdAndTypeMap();
        taskResp.setAppType(appIdAndTypeMap.get(taskResp.getAppId()));
        // 帮助前端处理附件类型
        Optional.ofNullable(taskResp.getExtraInfoDTO())
                .map(ExtraInfoDTO::getMessages)
                .filter(CollectionUtils::isNotEmpty)
                .ifPresent(messages -> messages.forEach(message -> {
                    message.setType(StrUtil.subAfter(message.getUrl(), ".", true));
                }));
        return taskResp;
    }

    private ToDoTaskResp getScheduleByCourseSingleId(Long courseSingleId, Long roleId) {
        return lessonScheduleFacade.getScheduleByCourseSingleId(courseSingleId, roleId);
    }

    /**
     * 日历小红点
     */
    public ScheduledDateListResp getScheduledIsExist(GetScheduleListReq req) {
        log.info("LekeScheduleFacade ### getScheduledIsExist is start...req={}", JSON.toJSONString(req));
        ScheduledDateListResp scheduledDateListResp = new ScheduledDateListResp();
        List<ToDoTaskResp> scheduleList = getScheduleList(req);
        if (CollectionUtils.isEmpty(scheduleList)) {
            return scheduledDateListResp;
        }
        Set<LocalDate> allDateList = new HashSet<>();// 存在日程的日期
        Set<LocalDate> pendingDateList = new HashSet<>(); // 需要处理日程的日期
        for (ToDoTaskResp taskResp : scheduleList) {
            List<LocalDate> dateList = getDateList(taskResp.getStartTime().toLocalDate(), taskResp.getTimeoutTime().toLocalDate());
            // 为什么会比时间，因为产品要求，在超时时间过了以后，无论什么状态，都要他完成
            if (WorkOrderState.PENDING.getCode().equals(taskResp.getState()) && taskResp.getTimeoutTime().isAfter(LocalDateTime.now())) {
                pendingDateList.addAll(dateList);
            } else {
                allDateList.addAll(dateList);
            }
        }
        scheduledDateListResp.setAllDateList(allDateList);
        scheduledDateListResp.setPendingDateList(pendingDateList);
        return scheduledDateListResp;
    }

    private List<LocalDate> getDateList(LocalDate startDate, LocalDate endDate) {
        List<LocalDate> dateRange = new ArrayList<>();
        // 添加开始日期
        dateRange.add(startDate);
        // 如果日期差大于1天，添加中间日期
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate);
        if (daysBetween > 1) {
            for (int i = 1; i < daysBetween; i++) {
                dateRange.add(startDate.plusDays(i));
            }
        }
        // 如果开始和结束不是同一天，添加结束日期
        if (daysBetween > 0) {
            dateRange.add(endDate);
        }
        return dateRange;
    }

    public ScheduleListResp getAllScheduleList(GetScheduleListReq req) {
        log.info("LekeScheduleFacade ### getAllScheduleList is start...req={}", JSON.toJSONString(req));
        ScheduleListResp scheduleListResp = new ScheduleListResp();
        List<ToDoTaskResp> scheduleList = getScheduleList(req);
        if (CollectionUtils.isEmpty(scheduleList)) {
            return scheduleListResp;
        }
        // 需求：默认是按照日程的开始时间排序，如果开始时间一样，按照创建时间排序，如果有跨天的，就要把这部分放在最前面
        // 先把跨天的日程都找出来，拆分成几天就有几个日程
        List<ToDoTaskResp> sortScheduleList = new ArrayList<>();
        Map<String, Integer> appIdAndTypeMap = lekeScheduleConfigProperties.getAppIdAndTypeMap();
        for (ToDoTaskResp taskResp : scheduleList) {
            taskResp.setAppType(appIdAndTypeMap.get(taskResp.getAppId()));
            List<LocalDate> dateList = getDateList(taskResp.getStartTime().toLocalDate(), taskResp.getTimeoutTime().toLocalDate());
            int size = dateList.size();
            if (size > 1) { // 大于1说明是跨天日程，这个时候就需要拆分
                for (int i = 1; i < dateList.size(); i++) {
                    LocalDate localDate = dateList.get(i);
                    ToDoTaskResp taskResp1 = new ToDoTaskResp();
                    BeanUtil.copyProperties(taskResp, taskResp1);
                    taskResp1.setSortLocalDate(localDate);

                    // 产品需求，跨天的日程，从次日开始，开始时间要变成一天的开始，结束时间是一天的结束
                    if (i != size-1) { //因为最后一天可能不是全天，所以这里要过滤掉
                        taskResp1.setIsAllDay(true);
                    }
                    sortScheduleList.add(taskResp1);
                }
            }
            taskResp.setSortLocalDate(dateList.get(0));
            sortScheduleList.add(taskResp);
        }
        List<ScheduleInfosResp> scheduleInfos = new ArrayList<>();
        Map<LocalDate, List<ToDoTaskResp>> groupToDoTaskMap = sortScheduleList.stream().collect(Collectors.groupingBy(ToDoTaskResp::getSortLocalDate));
        List<LocalDate> dateList = getDateList(req.getStartTime().toLocalDate(), req.getEndTime().toLocalDate());
        for (LocalDate date : dateList) {
            ScheduleInfosResp scheduleInfosResp = new ScheduleInfosResp();
            scheduleInfosResp.setDate(date);
            List<ToDoTaskResp> taskRespList = groupToDoTaskMap.get(date);
            if (CollectionUtils.isNotEmpty(taskRespList)) { // 按照产品要求的规则进行排序
                taskRespList.sort(Comparator.comparing(ToDoTaskResp::getStartTime).thenComparing(ToDoTaskResp::getTaskId));
                scheduleInfosResp.setTaskList(taskRespList);
            }
            scheduleInfos.add(scheduleInfosResp);
        }
        scheduleListResp.setScheduleInfos(scheduleInfos);
        return scheduleListResp;
    }

    private List<ToDoTaskResp> getScheduleList(GetScheduleListReq req) {
        List<ToDoTaskResp> scheduleListFromDb = getScheduleListFromInfra(req);// 一站式日程
        List<ToDoTaskResp> scheduleListByLekeLesson = getScheduleListFromLekeLesson(req); //乐课网的
        List<ToDoTaskResp> resultList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(scheduleListFromDb)) {
            resultList.addAll(scheduleListFromDb);
        }
        if (CollectionUtils.isNotEmpty(scheduleListByLekeLesson)) {
            resultList.addAll(scheduleListByLekeLesson);
        }
        return resultList;
    }

    private List<ToDoTaskResp> getScheduleListFromLekeLesson(GetScheduleListReq req) {
        if (Objects.equals(100L, req.getRoleId())) { // 100是学生
            return lessonScheduleFacade.getStudentScheduleList(req.getUserId(), req.getStartTime(), req.getEndTime());
        } else if (Objects.equals(101L, req.getRoleId())) { // 101是老师
            return lessonScheduleFacade.getTeacherScheduleList(req.getUserId(), req.getStartTime(), req.getEndTime());
        } else {
            return Lists.newArrayList();
        }
    }

    public List<ToDoTaskResp> getScheduleListFromInfra(GetScheduleListReq req) {
        SelectScheduleListReq queryReq = new SelectScheduleListReq();
        queryReq.setStartTime(req.getStartTime());
        queryReq.setEndTime(req.getEndTime());
        queryReq.setTaskTypes(Collections.emptyList());
        BaseUserInfo userInfo = new BaseUserInfo();
        userInfo.setUserId(req.getUserId());
        List<ToDoTaskResp> resultList = taskQueryFacade.getAuthScheduleQueryTaskList(queryReq, userInfo);
        if (CollectionUtils.isNotEmpty(resultList)) {
            Set<String> lekeScheduleAppIds = lekeScheduleConfigProperties.getAppIds();
            resultList = resultList.stream().filter(e -> lekeScheduleAppIds.contains(e.getAppId())).collect(Collectors.toList());
        }
        return resultList;
    }
}
