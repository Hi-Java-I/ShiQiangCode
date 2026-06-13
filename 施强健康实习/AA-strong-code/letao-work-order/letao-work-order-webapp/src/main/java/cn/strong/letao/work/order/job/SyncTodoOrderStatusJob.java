package cn.strong.letao.work.order.job;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.response.workorder.TodoOrderInfoResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.utils.DateUtil;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.entity.TaskInfo;
import com.alibaba.fastjson.JSON;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 同步待办工单状态-定时补偿
 */
@Component
@Slf4j
@RefreshScope
public class SyncTodoOrderStatusJob {

    @Resource
    private WorkorderInfoService workorderInfoService;

    @Resource
    private TaskInfoDao taskInfoDao;

    @XxlJob("syncTodoOrderStatusJob")
    public ReturnT<String> executeInternal() {
        String param = XxlJobHelper.getJobParam();
        XxlJobHelper.log("获取到的参数数据为：[{}]" + param);
        //获取待办工单和工单状态不一致的数据(默认前1小时到前半小时)
        List<TodoOrderInfoResp> todoOrderInfoResps = getTodoOrderList(param);
        if (CollectionUtil.isEmpty(todoOrderInfoResps)) {
            return null;
        }
        //获取待办工单信息
        Set<Long> toDoWorkId = todoOrderInfoResps.stream().map(TodoOrderInfoResp::getToDoworkOrderId).collect(Collectors.toSet());
        List<TaskInfo> taskInfoList = taskInfoDao.listByIds(toDoWorkId);
        if (CollectionUtil.isEmpty(taskInfoList)) {
            return null;
        }
        //组装待办工单数据
        List<TaskInfo> result = buildWorkOrderList(todoOrderInfoResps, taskInfoList);
        if (CollectionUtil.isNotEmpty(result)) {
            log.info("工单待办集合：{}", JSON.toJSONString(result.stream().map(TaskInfo::getId).collect(Collectors.toSet())));
            taskInfoDao.updateBatchById(result);
        }
        return ReturnT.SUCCESS;
    }

    private List<TodoOrderInfoResp> getTodoOrderList(String param) {
        //前1小时到前半小时之间
        LocalDateTime now = LocalDateTime.now();
        String endDate = DateUtil.getBeforeDate(now, 30);
        String startDate = DateUtil.getBeforeDate(now, 60);
        // 获取当前时间并减去14天
        LocalDateTime thirtyDaysAgo = now.minusDays(14);
        String beforeDayTime = thirtyDaysAgo.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        if (StringUtils.isNotEmpty(param)) {
            startDate = param;
        }
        //获取工单和待办状态不一致的数据
        return workorderInfoService.queryToDoWorkOrderByDate(startDate ,endDate, beforeDayTime);
    }

    private List<TaskInfo> buildWorkOrderList(List<TodoOrderInfoResp> todoOrderInfoResps, List<TaskInfo> taskInfoList) {
        Map<Long, TodoOrderInfoResp> map = todoOrderInfoResps.stream().collect(Collectors.toMap(TodoOrderInfoResp::getToDoworkOrderId, Function.identity(), (a, b) -> a));
        List<TaskInfo> result = new ArrayList<>();
        taskInfoList.forEach(taskInfo -> {
            TodoOrderInfoResp todoOrderInfoResp = map.get(taskInfo.getId());
            if (Objects.nonNull(todoOrderInfoResp)) {
                taskInfo.setState(todoOrderInfoResp.getWorkOrderStatus());
                taskInfo.setCompleteTime(todoOrderInfoResp.getCompleteTime());
                taskInfo.setModifiedOn(todoOrderInfoResp.getCompleteTime());
                result.add(taskInfo);
            }
        });
        return result;
    }
}
