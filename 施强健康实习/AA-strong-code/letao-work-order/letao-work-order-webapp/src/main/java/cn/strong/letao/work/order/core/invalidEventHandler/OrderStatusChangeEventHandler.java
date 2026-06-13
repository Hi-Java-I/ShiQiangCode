package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.PrescriptionStatusChangeEnum;
import cn.strong.letao.work.order.convert.WorkOrderInfoPgConvert;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.dao.mybatis.WorkorderInfoPostGreMapper;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderInfoPostGre;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.invalid.OrderStatusChangeEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 待支付工单
 * 处方订单状态变为全部购买，部分购买，已取消，已失效 已作废  --医助工单失效
 * 已失效 已作废 --销售工单失效
 * @author wj
 */
@Api("处方状态变更事件")
@Component
@RefreshScope
@Slf4j
public class OrderStatusChangeEventHandler extends InvalidCommonEventHandler<OrderStatusChangeEventReq, Object> {

    @Resource
    private WorkorderInfoPostGreMapper workorderInfoPostGreMapper;

    @Value("${letao.query.pg:false}")
    private Boolean queryPg;

    @Resource
    private TransactionTemplate transactionTemplate;

    @Override
    public OrderStatusChangeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,OrderStatusChangeEventReq.class);
    }

    @Override
//    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<OrderStatusChangeEventReq, Object> event) {
        checkParam(event);
        //查询失效工单 状态待分配，待处理，处理中
        List<WorkorderInfo> workOrderInfoListAll=queryInvalidWorkOrderList(event);

        //失效工单
        List<WorkorderInfo> workOrderInfoList=workOrderInfoListAll.stream().filter(info->
                !(WorkOrderType.DA_FOLLOW.getCode().equals(info.getType())&&WorkOrderState.DOING.getCode().equals(info.getState()))).collect(Collectors.toList());
        String processTitle = event.request().getProcessTitle();
        transactionTemplate.executeWithoutResult(transactionStatus -> {
            workOrderInfoListInvalid(workOrderInfoList, processTitle);

            //医助工单-处理中失效
            List<WorkorderInfo> assistantDoingInvalid = workOrderInfoListAll.stream().filter(info ->
                    WorkOrderType.DA_FOLLOW.getCode().equals(info.getType()) && WorkOrderState.DOING.getCode().equals(info.getState())).collect(Collectors.toList());
            globalCommonEventHandler.dealDoingInvalidBatch(assistantDoingInvalid);
            eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoListAll, event.request().getReason()));
        });

        Set<Long> bdWorkOrderIds = workOrderInfoList.stream()
                .filter(info -> WorkOrderType.AGENT.getCode().equals(info.getType()))
                .map(WorkorderInfo::getId)
                .collect(Collectors.toSet());
        event.response(WorkOrderResp.builder().workOrderIds(bdWorkOrderIds).build());
    }

    private void workOrderInfoListInvalid(List<WorkorderInfo> workOrderInfoList, String processTitle) {
        if(CollectionUtils.isEmpty(workOrderInfoList)){
            return;
        }
        //批量更新工单
        updateWorkOrderInfoBatch(workOrderInfoList,SecondStateEnum.CONDITION_INVALID.getCode());
        //批量更行工单流程
        saveWorkOrderProcessBatch(workOrderInfoList, processTitle);
        //批量发送消息
        globalCommonEventHandler.sendMessageUpdateStatusBatch(workOrderInfoList, MsgStatusEnum.FINISHED.getCode());
        globalCommonEventHandler.bdWorkOrderInvalidNotice(workOrderInfoList);
    }

    private List<WorkorderInfo> queryInvalidWorkOrderList(WorkOrderEvent<OrderStatusChangeEventReq, Object> event) {
        //查询工单类型
        Set<Integer> workOrderTypeSet = getWorkOrderTypeSet(event);

        List<WorkorderInfo> workOrderInfoList = null;
        if (BooleanUtil.isTrue(queryPg)) {
            log.info("queryToBePayListByPrescriptionId使用pg查询, prescriptionId={}", event.request().getPrescriptionId());
            List<WorkorderInfoPostGre> workOrderInfoPostGreList = workorderInfoPostGreMapper.queryToBePayListByPrescriptionId(
                    event.request().getPrescriptionId(), workOrderTypeSet, globalCommonEventHandler.getNoCompleteState());
            workOrderInfoList = WorkOrderInfoPgConvert.INSTANCE.toDTOs(workOrderInfoPostGreList);
        } else {
            log.info("queryToBePayListByPrescriptionId使用mysql查询, prescriptionId={}", event.request().getPrescriptionId());
            workOrderInfoList = workorderInfoService.queryToBePayListByPrescriptionId(
                    event.request().getPrescriptionId(), workOrderTypeSet, globalCommonEventHandler.getNoCompleteState());
        }
        return workOrderInfoList;
    }


    private Set<Integer> getWorkOrderTypeSet(WorkOrderEvent<OrderStatusChangeEventReq, Object> event) {
        Set<Integer> workOrderTypeSet=new HashSet<>();
        workOrderTypeSet.add(WorkOrderType.DA_FOLLOW.getCode());
        //处方状态为 已失效，已作废 销售工单也失效
        if(PrescriptionStatusChangeEnum.INVALID_STATUS.getCode().equals(event.request().getPrescriptionStatus())){
            workOrderTypeSet.add(WorkOrderType.BD_REPLY.getCode());
            workOrderTypeSet.add(WorkOrderType.AGENT.getCode());
        }
        return workOrderTypeSet;
    }

    private void saveWorkOrderProcessBatch(List<WorkorderInfo> workOrderInfoList, String processTitle) {
        if (CollectionUtils.isEmpty(workOrderInfoList)) {
            return;
        }
        List<WorkorderProcess> workorderProcessList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : workOrderInfoList) {
            WorkOrderContent workOrderContent = null;
            if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
                workOrderContent = globalCommonEventHandler.getAutoCompleteWorkOrderContent(workorderInfo);
            }
            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, workOrderContent, WorkOrderEventType.ORDER_STATUS_CHANGE_EVENT.getCode(),
                    workorderInfo.getState(), globalCommonEventHandler.getSubStateJson(SecondStateEnum.CONDITION_INVALID.getCode()));
            workorderProcess.setProcessTitle(StringUtils.defaultString(processTitle, ProcessTitleConstant.ASSISTANT_PRESCRIPTION_UPDATE_INVALID));
            workorderProcessList.add(workorderProcess);
        }
        workorderProcessService.saveBatch(workorderProcessList);
    }

    private void checkParam(WorkOrderEvent<OrderStatusChangeEventReq, Object> event) {
        Asserts.notNull(event.request(),"事件参数不能为空");
        Asserts.notEmpty(event.request().getEventName(),"事件名称不能为空");
        Asserts.notNull(event.request().getRequestId(),"requestId不能为空");
        Asserts.notNull(event.request().getTenantId(),"租户id不能为空");
        Asserts.notNull(event.request().getPrescriptionId(),"处方id不能为空");
        Asserts.notNull(event.request().getPrescriptionStatus(),"处方状态不能为空");
    }
}
