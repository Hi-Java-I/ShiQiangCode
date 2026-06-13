package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.task.TaskConstants;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.dto.BatchDealSubTaskRequest;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.health.WorkOrderFollowupProcessTitleVO;
import cn.strong.letao.work.order.model.request.invalid.FollowupReminderBdInvalidEventReq;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.drstrong.health.common.model.Result;
import com.google.common.collect.Lists;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author Mars
 * @date 2024/4/24 10:58
 */
@Api("复诊提醒BD工单失效")
@Component
@Slf4j
public class FollowupReminderBdInvalidEventHandler extends InvalidCommonEventHandler<FollowupReminderBdInvalidEventReq, Object> {

    @Resource
    private HealthDoctorAssistantClient healthDoctorAssistantClient;

    @Override
    public FollowupReminderBdInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, FollowupReminderBdInvalidEventReq.class);
    }

    private void checkParam(WorkOrderEvent<FollowupReminderBdInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        FollowupReminderBdInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getPrevHours(), "往前推多少小时不能为空");
    }

    @Override
    public void handle(WorkOrderEvent<FollowupReminderBdInvalidEventReq, Object> event) {
        checkParam(event);
        FollowupReminderBdInvalidEventReq request = event.request();
        List<WorkorderInfo> workOrderInfoList = queryFollowupReminderBdInvalidWorkOrder(request);
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        List<Long> allInvalidBdWorkOrderIdList = CollectionUtils.convertList(workOrderInfoList, WorkorderInfo::getId);
        List<List<Long>> invalidBdWorkorderIdPartList = Lists.partition(allInvalidBdWorkOrderIdList, 50);
        for (List<Long> invalidBdWorkOrderIdList : invalidBdWorkorderIdPartList) {
            try {
                doInvalidHandle(invalidBdWorkOrderIdList);
                eventRecordService.saveBatchEventRecord(createBusinessEventRecordReq(invalidBdWorkOrderIdList, event.request().getReason()));
            } catch (Exception e) {
                log.error("followupReminderBdInvalidEvent#doInvalidHandle exception, invalidBdWorkOrderIdList:{}, msg={}", invalidBdWorkOrderIdList, e.getMessage(), e);
            }
        }
        //处理子工单信息
        try {
            BatchDealSubTaskRequest batchDealSubTaskRequest = new BatchDealSubTaskRequest();
            //失效
            batchDealSubTaskRequest.setStatus(TaskConstants.THIRD_INTEGER);
            //复诊提醒BD工单失效
            batchDealSubTaskRequest.setType(TaskConstants.EIGHT_INTEGER);
            batchDealSubTaskRequest.setOrderList(allInvalidBdWorkOrderIdList);
            log.info("复诊提醒BD工单失效定时任务-工单ID集合allInvalidBdWorkOrderIdList：{}", JSON.toJSONString(allInvalidBdWorkOrderIdList));
            Result<Void> result = healthDoctorAssistantClient.dealSubTaskStatusByOrderId(batchDealSubTaskRequest);
            log.info("复诊提醒BD工单失效定时任务-结果值result：{}", JSON.toJSONString(result));
        } catch (Exception e) {
            log.info("复诊提醒BD工单失效定时任务-处理子工单失败：e:{}",JSON.toJSONString(e));
        }
    }

    private void doInvalidHandle(List<Long> invalidBdWorkOrderIdList) {
        log.info("followupReminderBdInvalidEvent invalidBdWorkOrderIdList:{}", invalidBdWorkOrderIdList);
        String ifFinishBdSubTask = healthDoctorAssistantClient.getIfFinishBdSubTask(invalidBdWorkOrderIdList);
        log.info("followupReminderBdInvalidEvent ifFinishBdSubTask:{}", ifFinishBdSubTask);
        Map<String, Object> ifFinishBdSubTaskMap = JsonUtils.parse(ifFinishBdSubTask);

        if (Objects.isNull(ifFinishBdSubTaskMap) || ifFinishBdSubTaskMap.get("data") == null) {
            log.error("followupReminderBdInvalidEvent#doInvalidHandle获取失败, invalidBdWorkOrderIdList:{}, ifFinishBdSubTaskJ={}", invalidBdWorkOrderIdList, ifFinishBdSubTaskMap);
            return;
        }
        List<WorkOrderFollowupProcessTitleVO> invalidWorkOrderList = JSON.parseArray(ifFinishBdSubTaskMap.get("data").toString(), WorkOrderFollowupProcessTitleVO.class) ;
        if (CollectionUtils.isEmpty(invalidWorkOrderList)) {
            log.info("followupReminderBdInvalidEvent#doInvalidHandle获取数据为空, invalidBdWorkOrderIdList:{}, ifFinishBdSubTaskJ={}", invalidBdWorkOrderIdList, ifFinishBdSubTaskMap);
            return;
        }

        String subState = globalCommonEventHandler.getSubStateJson(SecondStateEnum.CONDITION_INVALID.getCode());
        for (WorkOrderFollowupProcessTitleVO workOrderFollowupProcessTitleVO : invalidWorkOrderList) {
            // 失效工单处理
            invalidBdWorkOrder(workOrderFollowupProcessTitleVO, subState);
        }
    }

    private void invalidBdWorkOrder(WorkOrderFollowupProcessTitleVO workOrderFollowupProcessTitleVO, String subState) {
        Long workOrderId = workOrderFollowupProcessTitleVO.getWorkOrderId();
        WorkorderInfo workorderInfo = workorderInfoService.getById(workOrderId);
        if (Objects.isNull(workorderInfo)) {
            return;
        }

        WorkorderInfo updateWorkorderInfo = new WorkorderInfo();
        updateWorkorderInfo.setId(workOrderId);
        updateWorkorderInfo.setState(WorkOrderState.INVALID.getCode());
        updateWorkorderInfo.setSubState(subState);
        updateWorkorderInfo.setCompleteUserId(0L);
        LocalDateTime nowTime = LocalDateTime.now();
        updateWorkorderInfo.setCompleteTime(nowTime);
        updateWorkorderInfo.setDuration(Duration.between(workorderInfo.getStartTime(), nowTime).getSeconds());

        workorderInfoService.updateById(updateWorkorderInfo);

        WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, null, WorkOrderEventType.NEW_FOLLOWUP_REMINDER_INVALID_EVENT.getCode(), WorkOrderState.INVALID.getCode(), subState);
        String processTitle = workOrderFollowupProcessTitleVO.getProcessTitle();
        workorderProcess.setProcessTitle(processTitle == null ? ProcessTitleConstant.ASSISTANT_COMMON_CONDITION_INVALID : processTitle);
        workorderProcessService.save(workorderProcess);

        // 失效BD工单关联的待办
        globalCommonEventHandler.invalidRelatedTodoTask(workorderInfo);
    }

    private List<WorkorderInfo> queryFollowupReminderBdInvalidWorkOrder(FollowupReminderBdInvalidEventReq request) {
        LocalDateTime prevDateTime = LocalDateTime.now().minusHours(request.getPrevHours());
        LocalDateTime beginDateTime = LocalDateTimeUtil.beginOfDay(prevDateTime);
        LocalDateTime endDateTime = LocalDateTimeUtil.endOfDay(prevDateTime);
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        //灰度测试使用
        if (Objects.nonNull(request.getOrderId())) {
            queryWrapper.eq("id",request.getOrderId());
            return workorderInfoService.list(queryWrapper);
        }
        queryWrapper.eq("business_type", WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getPendingState());
        queryWrapper.in("source", Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode()));
        queryWrapper.gt("created_on", beginDateTime);
        queryWrapper.lt("created_on", endDateTime);
        queryWrapper.eq("type", WorkOrderType.BD_REPLY.getCode());
        queryWrapper.select("id");
        return workorderInfoService.list(queryWrapper);
    }

    private List<BusinessEventRecordReq> createBusinessEventRecordReq(List<Long> ids, String eventReason) {
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<WorkorderInfo> infos = workorderInfoService.getByIds(ids);
        for (WorkorderInfo workorderInfo : infos) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(BuriedPointEventType.WORK_ORDER_INVALID_EVENT.getCode());
            businessEventRecordReq.setEventReason(eventReason);
            businessEventRecordReq.setEventTime(LocalDateTime.now());
            if (!Objects.equals(workorderInfo.getBelongUserId(), 0L)) {
                businessEventRecordReq.setEventUser(workorderInfo.getBelongUserId());
            }
            businessEventRecordReqs.add(businessEventRecordReq);
        }
        return businessEventRecordReqs;
    }

}
