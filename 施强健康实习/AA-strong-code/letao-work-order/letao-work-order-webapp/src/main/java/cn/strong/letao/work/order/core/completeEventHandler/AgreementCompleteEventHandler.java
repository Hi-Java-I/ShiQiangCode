package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.complete.AgreementCompleteEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * @author wangjie
 */
@Api("协定方工单完成事件")
@Component
@Slf4j
public class AgreementCompleteEventHandler extends BaseCompleteEventHandler<AgreementCompleteEventReq, Object>{
    @Override
    public AgreementCompleteEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, AgreementCompleteEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<AgreementCompleteEventReq, Object> event) {
        checkParam(event);
        WorkorderInfo workorderInfo=queryWorkOrderList(event.request());
        Asserts.notNull(workorderInfo,"协定方编号"+event.request().getOrderSn()+"对应的工单不存在");
        //更新工单信息
        updateWorkOrderInfo(workorderInfo);
        //保存工单流程
        saveWorkOrderCompleteProcess(workorderInfo,event.request().getProcessTitle(), WorkOrderEventType.AGREEMENT_COMPLETE_EVENT);
        //完成通知消息
        globalCommonEventHandler.sendMessageUpdateStatus(workorderInfo, MsgStatusEnum.FINISHED.getCode());
        //工单完成查询相关工单进行失效处理
        eventRecordService.saveEventRecord(workorderInfo, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, event.request().getReason());
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId())).build());
    }

    private void checkParam(WorkOrderEvent<AgreementCompleteEventReq, Object> event) {
        Asserts.notNull(event);
        AgreementCompleteEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getOrderSn());
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    private WorkorderInfo queryWorkOrderList(AgreementCompleteEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info_orderSn","\""+request.getOrderSn()+"\"");
        queryWrapper.in("business_type", getBusinessType());
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private Set<Integer> getBusinessType() {
        Set<Integer> typeSet=new HashSet<>();
        typeSet.add(WorkOrderBusinessType.AGREEMENT_APPROVAL.getCode());
        typeSet.add(WorkOrderBusinessType.AGREEMENT_DOCTOR_FAIL.getCode());
        return typeSet;
    }
}
