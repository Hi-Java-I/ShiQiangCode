package cn.strong.letao.work.order.job;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.bo.SubStateBo;
import cn.strong.letao.work.order.model.dto.InvalidDTO;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.invalid.BizInvalidReq;
import cn.strong.letao.work.order.model.request.query.QueryWorkOrderListReq;
import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 跟进工单超时未处理失效任务 1分钟执行一次
 *
 * @Author: zsy
 * @Date: 2024/8/5 10:46
 */
@Component
@Slf4j
@RefreshScope
public class DaWorkOrderOverTimeInvalidJob {

    @Resource
    private WorkOrderService workOrderService;

    @Resource
    private WorkorderInfoService workorderInfoService;

    /**
     * 未处理失效时间(48小时)
     */
    @Value("${work.order.doctor-assistant.event.invalid.time:48}")
    private Integer invalidTime;

    @Value("${work.order.doctor-assistant.event.invalid.24time:24}")
    private Integer invalid24Time;

    @Value("${work.order.doctor-assistant.event.invalid.query.date:3}")
    private Integer queryDate;

    @XxlJob("daWorkOrderOverTimeInvalidJob")
    public ReturnT<String> executeInternal() {
        log.info("daWorkOrderOverTimeInvalidJob executeInternal, swTraceId={}", TraceContext.traceId());
        List<WorkorderInfo> workorderInfos = queryWorkOrderList(invalidTime);
        workorderInfos.addAll(queryWorkOrderList(invalid24Time));
        if (CollectionUtils.isEmpty(workorderInfos)) {
            return ReturnT.SUCCESS;
        }

        BizInvalidReq bizInvalidReq = new BizInvalidReq();
        bizInvalidReq.setEventName(WorkOrderEventConst.BIZ_INVALID_EVENT_V2);
        bizInvalidReq.setSecondState(SecondStateEnum.CONDITION_INVALID.getCode());
        bizInvalidReq.setEventType(WorkOrderEventType.BIZ_INVALID_EVENT_V2.getCode());
        ArrayList<InvalidDTO> invalidDTOS = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workorderInfos) {
            InvalidDTO invalidDTO = new InvalidDTO();
            invalidDTO.setWorkOrderId(workorderInfo.getId());
            invalidDTO.setSecondState(SecondStateEnum.CONDITION_INVALID.getCode());
            invalidDTO.setEventType(WorkOrderEventType.BIZ_INVALID_EVENT_V2.getCode());
            WorkOrderContent workOrderContent = new WorkOrderContent();
            workOrderContent.setDetail(OperateActionEnum.ASSISTANT_OVERTIME_INVALID_WORK_ORDER.getName());
            workOrderContent.setOperateAction(OperateActionEnum.ASSISTANT_OVERTIME_INVALID_WORK_ORDER.getCode());
            workOrderContent.setOperateAccount("系统");
            workOrderContent.setOperateTime(new Date());
            workOrderContent.setProcessorName("-");
            workOrderContent.setReason(String.format("健管工单%d小时未处理，自动失效", get48DaBusinessType().contains(workorderInfo.getBusinessType()) ? invalidTime : invalid24Time));
            invalidDTO.setContent(workOrderContent);
            invalidDTOS.add(invalidDTO);
        }
        bizInvalidReq.setInvalidList(invalidDTOS);
        String workOrderIdStr = invalidDTOS.stream().map(InvalidDTO::getWorkOrderId).map(String::valueOf).collect(Collectors.joining(","));
        log.info("定时任务失效健管未处理的工单，workOrderIds={}", workOrderIdStr);
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(bizInvalidReq));
        workOrderService.eventHandler(jsonObject);
        return ReturnT.SUCCESS;
    }


    private List<WorkorderInfo> queryWorkOrderList(Integer invalidTime) {
        QueryWorkOrderListReq queryReq = new QueryWorkOrderListReq();
        queryReq.setTenantId(TenantIdEnum.STRONG_HEALTH.getCode());
        LocalDateTime endTime = LocalDateTime.now().minusHours(invalidTime);
        LocalDateTime beginTime = endTime.minusDays(queryDate);
        queryReq.setCreatedOnFrom(beginTime);
        queryReq.setCreatedOnTo(endTime);
        if (invalidTime.equals(invalid24Time)) {
            queryReq.setBusinessTypes(get24DaBusinessType());
        }else {
            queryReq.setBusinessTypes(get48DaBusinessType());
        }
        return workorderInfoService.queryUntreatedWorkOrder(queryReq);
    }

    private Set<Integer> get48DaBusinessType() {
        Set<Integer> types = new HashSet<>();
        types.add(WorkOrderBusinessType.GUIDE_CONSULT.getCode());
        types.add(WorkOrderBusinessType.SUPPLEMENT_MEDICAL_RECORD.getCode());
        types.add(WorkOrderBusinessType.FOLLOWUP_DATE_DISAGREE.getCode());
        types.add(WorkOrderBusinessType.FOLLOWUP_DATE_UN_CONFIRM.getCode());
        types.add(WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        types.add(WorkOrderBusinessType.TO_BE_PAY.getCode());
        types.add(WorkOrderBusinessType.SIGN_FOR.getCode());
        types.add(WorkOrderBusinessType.EFFECTIVENESS_TRACK.getCode());
        types.add(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        types.add(WorkOrderBusinessType.EFFECTIVE_SCAN_CODE.getCode());
        types.add(WorkOrderBusinessType.EFFECTIVENESS_EVAL.getCode());
        types.add(WorkOrderBusinessType.FOLLOWUP_TRACK.getCode());
        types.add(WorkOrderBusinessType.HUIHUI_PRIVATE_CHAT.getCode());
        types.add(WorkOrderBusinessType.DOCTOR_PRIVATE_CHAT.getCode());
        types.add(WorkOrderBusinessType.BD_ASSISTANT.getCode());
        types.add(WorkOrderBusinessType.REQUIREMENT_TRACKING.getCode());
        types.add(WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getCode());
        return types;
    }

    private Set<Integer> get24DaBusinessType() {
        Set<Integer> types = new HashSet<>();
        types.add(WorkOrderBusinessType.PHONE_CONSULT.getCode());
        return types;
    }

}
