package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.PrescriptionWaitPurchaseNumInvalidEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Api("处方待购数量失效")
@Component("prescriptionWaitPurchaseNumInvalidEventHandler")
public class PrescriptionWaitPurchaseNumInvalidEventHandler extends InvalidCommonEventHandler<PrescriptionWaitPurchaseNumInvalidEventReq,Object>{

    @Override
    public PrescriptionWaitPurchaseNumInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,PrescriptionWaitPurchaseNumInvalidEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<PrescriptionWaitPurchaseNumInvalidEventReq, Object> event) {
        checkParam(event);
        PrescriptionWaitPurchaseNumInvalidEventReq request = event.request();
        List<WorkorderInfo> workOrderInfoList = queryNoInvalidWorkOrder(request);
        //失效工单处理
        invalidBatchCommonDeal(workOrderInfoList,"BD第二天晚上6点前未完成，工单失效", WorkOrderEventType.PRESCRIPTION_WAIT_PURCHASE_NUM_INVALID_EVENT.getCode());
        //埋点
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, "");
        event.response(setResult(workOrderInfoList));
    }

    private List<WorkorderInfo> queryNoInvalidWorkOrder(PrescriptionWaitPurchaseNumInvalidEventReq request) {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        LocalDateTime yesterdayStart = yesterday.atStartOfDay();
        LocalDateTime yesterdayEnd = yesterday.atTime(LocalTime.MAX);
        LambdaQueryWrapper<WorkorderInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WorkorderInfo::getTenantId, TenantIdEnum.STRONG_HEALTH.getCode())
                .eq(WorkorderInfo::getIsDeleted, IsDeleteEnum.NOT_DELETE.getCode())
                .in(WorkorderInfo::getBusinessType, getBusinessType())
                .in(WorkorderInfo::getState, globalCommonEventHandler.getNoCompleteState())
                .between(WorkorderInfo::getStartTime, yesterdayStart, yesterdayEnd);
        return workorderInfoService.list(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<PrescriptionWaitPurchaseNumInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        PrescriptionWaitPurchaseNumInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    private Set<Integer> getBusinessType() {
        Set<Integer> typeSet = new HashSet<>();
        typeSet.add(WorkOrderBusinessType.PRESCRIPTION_WAIT_PURCHASE_NUM.getCode());
        return typeSet;
    }

    private WorkOrderResp setResult(List<WorkorderInfo> workOrderInfoList) {
        if(workOrderInfoList==null){
            workOrderInfoList=new ArrayList<>();
        }
        return WorkOrderResp.builder().workOrderIds(workOrderInfoList.stream().map(WorkorderInfo::getId).collect(Collectors.toSet())).build();
    }
}
