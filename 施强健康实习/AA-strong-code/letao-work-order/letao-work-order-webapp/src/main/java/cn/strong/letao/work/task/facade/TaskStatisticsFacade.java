package cn.strong.letao.work.task.facade;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.leke.common.utils.BeanUtils;
import cn.strong.letao.work.order.model.WorkorderStatTimeSectionConfig;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.task.TaskHandlingStatReq;
import cn.strong.letao.work.order.model.request.task.TaskSummaryStatReq;
import cn.strong.letao.work.order.model.request.task.stat.TaskDayStatQueryReq;
import cn.strong.letao.work.order.model.request.task.stat.TaskDurationDayStatQueryReq;
import cn.strong.letao.work.order.model.response.task.TaskHandlingStatResp;
import cn.strong.letao.work.order.model.response.task.TaskSummaryStatResp;
import cn.strong.letao.work.order.service.WorkorderStatTimeSectionConfigService;
import cn.strong.letao.work.order.vo.statistics.TaskDurationStatVO;
import cn.strong.letao.work.order.vo.statistics.TaskStateStatVO;
import cn.strong.letao.work.order.vo.statistics.TaskTypeStatVO;
import cn.strong.letao.work.task.dao.TaskDayStatDao;
import cn.strong.letao.work.task.dao.TaskDurationDayStatDao;
import cn.strong.letao.work.task.entity.TaskDayStat;
import cn.strong.letao.work.task.entity.TaskDurationDayStat;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

/**
 * 任务统计服务
 *
 * @author Mars
 * @date 2023/3/30 13:31
 */
@Service
public class TaskStatisticsFacade {

    @Resource
    private TaskDayStatDao taskDayStatDao;

    @Resource
    private ThreadPoolExecutor dtpExecutor1;

    @Resource
    private WorkorderStatTimeSectionConfigService workorderStatTimeSectionConfigService;

    @Resource
    private TaskDurationDayStatDao taskDurationDayStatDao;

    public TaskSummaryStatResp summaryStat(TaskSummaryStatReq req, TaskAuthInfo taskAuthInfo) throws Exception {
        TaskSummaryStatResp resultResponse = new TaskSummaryStatResp();

        TaskDayStatQueryReq finalQuery = getTaskDayStatQueryReq(req.getStartTime(), req.getEndTime(), taskAuthInfo);

        // 3、获取任务统计数据
        // 统计数据包括：各任务类型下的任务数量和任务耗时，为了加快查询速度，异步查询任务数量和任务耗时数据
        CompletableFuture<Void> businessTypeWorkOrderFuture = CompletableFuture.runAsync(() -> {
            List<TaskTypeStatVO> taskTypeStatList = getTaskTypeStatList(finalQuery);
            resultResponse.setTaskTypeStats(taskTypeStatList);
        }, dtpExecutor1);

        CompletableFuture<Void> durationStatFuture = CompletableFuture.runAsync(() -> {
            List<TaskDurationStatVO> durationStatList = getTaskDurationStatList(finalQuery);
            resultResponse.setTaskDurationStats(durationStatList);
        }, dtpExecutor1);

        // 等待所有任务执行完
        CompletableFuture.allOf(businessTypeWorkOrderFuture, durationStatFuture).get();

        return resultResponse;
    }

    private List<TaskDurationStatVO> getTaskDurationStatList(TaskDayStatQueryReq query) {
        TaskDurationDayStatQueryReq queryRequest = new TaskDurationDayStatQueryReq();
        BeanUtils.copyProperties(queryRequest, query);

        // 获取所有区间的任务数量记录
        List<TaskDurationDayStat> taskDurationDayStatList = taskDurationDayStatDao.getTaskDurationDayStatList(queryRequest);

        // 获取每个区间的任务数量
        Map<Long, Integer> sectionTaskCntMap = taskDurationDayStatList.stream()
                .collect(Collectors.groupingBy(TaskDurationDayStat::getSectionId, Collectors.summingInt(TaskDurationDayStat::getTaskCnt)));

        List<TaskDurationStatVO> durationStatList = Lists.newArrayList();
        Map<Long, String> sectionConfigMap = CollectionUtils.toMap(workorderStatTimeSectionConfigService.list(), WorkorderStatTimeSectionConfig::getId, WorkorderStatTimeSectionConfig::getSectionName);
        sectionTaskCntMap.forEach((sectionId, taskCnt) -> {
            TaskDurationStatVO durationStatVO = new TaskDurationStatVO();
            durationStatVO.setSectionId(sectionId);
            durationStatVO.setSectionName(sectionConfigMap.get(sectionId));
            durationStatVO.setTaskCnt(taskCnt);
            durationStatList.add(durationStatVO);
        });

        durationStatList.sort(Comparator.comparing(TaskDurationStatVO::getSectionId).reversed());

        return durationStatList;
    }

    private List<TaskTypeStatVO> getTaskTypeStatList(TaskDayStatQueryReq query) {
        List<TaskDayStat> taskDayStatList = taskDayStatDao.getTaskDayStatList(query);

        Map<Integer, List<TaskDayStat>> taskTypeStatMap = CollectionUtils.getMapGroupByFeature(taskDayStatList, TaskDayStat::getType);

        List<TaskTypeStatVO> taskTypeStatList = Lists.newArrayList();
        taskTypeStatMap.forEach((businessType, workOrderStatList) -> {
            TaskTypeStatVO businessTypeWorkOrderVO = new TaskTypeStatVO();
            businessTypeWorkOrderVO.setType(businessType);

            TaskStateStatVO stateStatVO = new TaskStateStatVO();
            // 产品需求：未完成 = 待确认 + 待处理 + 处理中 + 已超时
            // 实际实现：未完成 = 待处理（含已超时）+ 处理中（含已超时）+ 待确认（含已超时）+ 已拒绝（含已超时）
            stateStatVO.setPendingTaskCnt(workOrderStatList.stream().mapToInt(e -> e.getPendingTaskCntCreated() + e.getProcessingTaskCntCreated() + e.getConfirmTaskCntCreated() + e.getDenyTaskCntCreated()).sum());
            stateStatVO.setCompletedTaskCnt(workOrderStatList.stream().mapToInt(TaskDayStat::getCompletedTaskCntCreated).sum());
            stateStatVO.setInvalidTaskCnt(workOrderStatList.stream().mapToInt(TaskDayStat::getInvalidTaskCntCreated).sum());
            businessTypeWorkOrderVO.setStateStatVO(stateStatVO);

            taskTypeStatList.add(businessTypeWorkOrderVO);
        });

        // 数据是0的话不需要展示数据
        taskTypeStatList.removeIf(t -> t.getTaskCnt() == 0);

        taskTypeStatList.sort(Comparator.comparing(TaskTypeStatVO::getType));

        return taskTypeStatList;
    }

    public List<TaskHandlingStatResp> handlingStat(TaskHandlingStatReq req, TaskAuthInfo taskAuthInfo) {
        Date startTime = req.getStartTime();
        Date endTime = req.getEndTime();
        long betweenDays = DateUtil.betweenDay(startTime, endTime, false);
        Asserts.isTrue(betweenDays <= 365, "筛选日期范围不能超过1年");

        // 1、设置查询条件
        TaskDayStatQueryReq query = getTaskDayStatQueryReq(startTime, endTime, taskAuthInfo);

        // 2、查询每日任务处理数量记录
        List<TaskDayStat> taskDayStatList = taskDayStatDao.getTaskDayStatList(query);

        // 3、封装VO返回
        Map<Date, List<TaskDayStat>> dateTaskStatMap = CollectionUtils.getMapGroupByFeature(taskDayStatList, TaskDayStat::getStatDate);
        List<TaskHandlingStatResp> resultList = Lists.newArrayList();
        dateTaskStatMap.forEach((statDate, taskDayStats) -> {
            TaskHandlingStatResp taskHandlingStatResp = new TaskHandlingStatResp();
            taskHandlingStatResp.setStatDate(statDate);
            taskHandlingStatResp.setCreateTaskCnt(taskDayStats.stream().mapToInt(TaskDayStat::getCreateTaskCnt).sum());
            taskHandlingStatResp.setCompletedTaskCnt(taskDayStats.stream().mapToInt(TaskDayStat::getCompletedTaskCnt).sum());
            taskHandlingStatResp.setOvertimeTaskCnt(taskDayStats.stream().mapToInt(TaskDayStat::getOvertimeTaskCnt).sum());
            resultList.add(taskHandlingStatResp);
        });

        // 补充任务统计全为0的数据【因为大数据不会保存这部分数据】
        Set<Date> existDates = dateTaskStatMap.keySet();
        addEmptyTaskHandlingStatData(startTime, endTime, existDates, resultList);

        // 每日任务处理情况按统计日期升序排列
        resultList.sort(Comparator.comparing(TaskHandlingStatResp::getStatDate));

        return resultList;
    }

    private void addEmptyTaskHandlingStatData(Date startTime, Date endTime, Set<Date> existDates, List<TaskHandlingStatResp> resultList) {
        List<DateTime> allDateList = cn.hutool.core.date.DateUtil.rangeToList(startTime, endTime, DateField.DAY_OF_YEAR);
        Collection<Date> subtractDates = org.apache.commons.collections4.CollectionUtils.subtract(allDateList, existDates);

        List<TaskHandlingStatResp> emptyTaskHandlingList = CollectionUtils.convertToList(subtractDates, statDate -> {
            TaskHandlingStatResp emptyTaskHandlingStat = new TaskHandlingStatResp();
            emptyTaskHandlingStat.setStatDate(statDate);
            return emptyTaskHandlingStat;
        });
        resultList.addAll(emptyTaskHandlingList);
    }

    private TaskDayStatQueryReq getTaskDayStatQueryReq(Date startTime, Date endTime, TaskAuthInfo taskAuthInfo) {
        TaskDayStatQueryReq query = new TaskDayStatQueryReq();
        query.setSystemId(taskAuthInfo.getSystemId());
        query.setTenantId(taskAuthInfo.getOrgRootId());
        query.setStatDateFrom(startTime);
        query.setStatDateTo(endTime);
        return query;
    }
}
