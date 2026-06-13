package cn.strong.letao.work.order.core.invalid;


import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.completeEventHandler.ReminderAutoBatchCompleteEventHandler;
import cn.strong.letao.work.order.core.createEventHandler.WorkOrderProcessCreateBatchEventHandler;
import cn.strong.letao.work.order.core.invalidEventHandler.ReminderBatchInvalidEventHandler;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.WorkOrderProcessCreateEventReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderAutoCompleteEventReq;
import cn.strong.letao.work.order.model.request.invalid.ReminderInvalidEventBatchReq;
import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
import cn.strong.letao.work.order.service.WorkOrderService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;

import javax.annotation.Resource;
import java.util.*;

public class ReminderTest extends SpringBootTests {

    @Resource
    private ReminderBatchInvalidEventHandler handler;
    @Resource
    private WorkOrderProcessCreateBatchEventHandler logHandler;
    @Resource
    private ReminderAutoBatchCompleteEventHandler reminderAutoBatchCompleteEventHandler;

    @Test
    public void test1(){
        List<ReminderInvalidEventBatchReq> list = new ArrayList<>();
        ReminderInvalidEventBatchReq req = new ReminderInvalidEventBatchReq();
        req.setWorkOrderId(22240272L);
        req.setStateTag(6);
        req.setProcessTitle("工单失效，触发条件为：XXXXX");
        WorkOrderContent content = new WorkOrderContent();
        content.setOperateAction(OperateActionEnum.INVALID.getCode());
        content.setProcessorName("系统");
        content.setOperateTime(new Date());
        content.setDetail("工单失效，触发条件为：XXXXXX");
        req.setContent(content);
        list.add(req);
        WorkOrderEvent request = WorkOrderEvent.create(list);
        handler.handle(request);
    }

    @Test
    public void test2(){
        List<WorkOrderProcessCreateEventReq> list = new ArrayList<>();
        WorkOrderProcessCreateEventReq req = new WorkOrderProcessCreateEventReq();
        req.setWorkOrderId(22240272L);
        req.setRequestId(IdWorker.getId());
        req.setProcessTitle("工单自动完成，触发条件为：XXXXX");
        WorkOrderContent content = new WorkOrderContent();
        content.setOperateAction(OperateActionEnum.INVALID.getCode());
        content.setProcessorName("健管-测试");
        content.setOperateTime(new Date());
        content.setDetail("工单自动完成，触发条件为：XXXXX");
        req.setContent(content);
        list.add(req);
        WorkOrderEvent request = WorkOrderEvent.create(list);
        logHandler.handle(request);
    }

    @Test
    public void test3(){
        List<ReminderAutoCompleteEventReq> list = new ArrayList<>();
        ReminderAutoCompleteEventReq req = new ReminderAutoCompleteEventReq();
        req.setWorkOrderId(22240272L);
        req.setRequestId(IdWorker.getId());
        req.setProcessTitle("XXX医生自动完成，触发条件为：XXXXX");
        WorkOrderContent content = new WorkOrderContent();
        content.setOperateAction(OperateActionEnum.COMPLETE_AUTO_COMPLETE.getCode());
        content.setProcessorName("健管-测试");
        content.setOperateTime(new Date());
        content.setDetail("XX患者/XX医生子工单，自动完成，触发条件为：XXXXXX");
        req.setContent(content);
        list.add(req);
        WorkOrderEvent request = WorkOrderEvent.create(list);
        reminderAutoBatchCompleteEventHandler.handle(request);
    }


    @Resource
    WorkOrderService workOrderService;
    @Value("${work.order.toBePay.timeoutTime:2}")
    private Integer timeoutTime;
    @Value("${work.order.renewal.timeoutTime:360}")
    private Integer renewalTimeoutTime;

    @Test
    public void executeInternal() {
        OverdueEventReq overdueEventReq = new OverdueEventReq();
        overdueEventReq.setEventName("toBePayOverdueEvent");
        overdueEventReq.setNoDealMinute(timeoutTime);
        overdueEventReq.setRenewalNoDealMinute(renewalTimeoutTime);
        overdueEventReq.setState(WorkOrderState.PENDING.getCode());
        overdueEventReq.setBusinessTypes(overdueBusinessTypeSet());
        overdueEventReq.setTypes(getBdTypeSet());
        JSONObject jsonObject = JSON.parseObject(JsonUtils.toJSONString(overdueEventReq));
        workOrderService.eventHandler(jsonObject);
    }

    private Set<Integer> overdueBusinessTypeSet() {
        Set<Integer> overdueSet=new HashSet<>();
        overdueSet.add(WorkOrderBusinessType.TO_BE_PAY.getCode());
        overdueSet.add(WorkOrderBusinessType.RENEWAL_APPLICATION.getCode());
        overdueSet.add(WorkOrderBusinessType.SIGN_FOR.getCode());
        overdueSet.add(WorkOrderBusinessType.FOLLOWUP_REMINDER.getCode());
        return overdueSet;
    }

    private Set<Integer> getBdTypeSet() {
        Set<Integer> typeSet=new HashSet<>();
        typeSet.add(WorkOrderType.BD_REPLY.getCode());
        typeSet.add(WorkOrderType.AGENT.getCode());
        return typeSet;
    }
}
