package cn.strong.letao.work.order.core.transfer;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.TransferStatusEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.transfer.TransmitEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.DoingInvalidWorkOrderInfo;
import cn.strong.letao.work.order.model.response.healthResponse.TransferEventRespDto;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.ConvertUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 转交事件处理器
 */
@Component
@Slf4j
public class TransmitEventHandler extends CommonTransferEventHandler<TransmitEventReq, TransferEventRespDto> {
    @Resource
    WorkorderInfoService workorderInfoService;
    @Resource
    WorkorderProcessService workorderProcessService;
    @Resource
    UserSelectFacade userSelectFacade;
    @Resource
    GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    EventRecordService eventRecordService;

    @Override
    public TransmitEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, TransmitEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<TransmitEventReq, TransferEventRespDto> event) {
        checkParam(event);
        TransmitEventReq request = event.request();
        event.response();
        WorkorderInfo workOrderInfo = workorderInfoService.getById(request.getWorkOrderId());
        Asserts.notNull(workOrderInfo, "根据工单id,未找到工单");
        TransferEventRespDto transferEventRespDto = checkWorkOrderList(workOrderInfo, request.getIsCompleteDoingInvalid());
        event.response(transferEventRespDto);

        if (TransferStatusEnum.EXIST_DOING_INVALID.getCode().equals(transferEventRespDto.getTransferStatus())) {
            return;
        }
        //处理中失效 -变成已完成
        List<WorkorderInfo> doingInvalidList = completeDoingInvalidList(request.getCompleteStateMap(), workOrderInfo);
        //处理正常转让的工单
        dealTransferList(workOrderInfo, doingInvalidList, event);

        BuriedPointEventType type = BuriedPointEventType.WORK_ORDER_TRANSFER;
        if (CollectionUtils.isNotEmpty(doingInvalidList)) {
            type = BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT;
        }
        eventRecordService.saveEventRecord(workOrderInfo, type, request.getReason());
    }

    private void dealTransferList(WorkorderInfo workorderInfo, List<WorkorderInfo> doingInvalidList, WorkOrderEvent<TransmitEventReq, TransferEventRespDto> event) {
        TransmitEventReq request = event.request();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(request.getBelongUserErpSn());
        //更新工单状态 -并返回
        updateWorkOrder(workorderInfo, userInfo.getUserId(), request, request.getBelongUserId());
        WorkOrderContent content = getWorkOrderContent(request);
        //保存工单过程
        saveWorkOrderProcess(workorderInfo, content);
        setTransferResponse(workorderInfo, doingInvalidList, event.response());
    }

    private void setTransferResponse(WorkorderInfo workorderInfo, List<WorkorderInfo> doingInvalidList, TransferEventRespDto transferEventRespDto) {
        List<Long> workOrderIdList = Collections.singletonList(workorderInfo.getId());
        transferEventRespDto.setSuccessIdList(workOrderIdList);
        transferEventRespDto.setDoingInvalidIdList(ConvertUtils.sourceToTarget(doingInvalidList, DoingInvalidWorkOrderInfo.class));
    }

    private List<WorkorderInfo> completeDoingInvalidList(Map<Long, Integer> completeStateMap, WorkorderInfo workorderInfo) {
        List<WorkorderInfo> doingInvalidList = new ArrayList<>();
        if (WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            //处理中已失效
            if (healthExtraInfo.getIsDoingInvalid() == 1) {
                doingInvalidList.add(workorderInfo);
            }
        }

        if (CollectionUtils.isEmpty(doingInvalidList)) {
            return new ArrayList<>();
        }
        //批量完成工单
        completeBatch(completeStateMap, doingInvalidList);
        return doingInvalidList;
    }

    private void completeBatch(Map<Long, Integer> completeStateMap, List<WorkorderInfo> doingInvalidList) {
        if (Objects.isNull(completeStateMap)) {
            completeStateMap = Maps.newHashMap();
        }
        List<WorkorderInfo> updateWorkorderInfoList = new ArrayList<>();
        List<WorkorderProcess> workorderProcessList = new ArrayList<>();
        for (WorkorderInfo workorderInfo : doingInvalidList) {
            WorkorderInfo update = new WorkorderInfo();
            update.setId(workorderInfo.getId());
            update.setState(WorkOrderState.FINISHED.getCode());
            update.setSubState(globalCommonEventHandler.getSubStateJson(completeStateMap.get(workorderInfo.getId())));
            update.setCompleteTime(LocalDateTime.now());
            update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
            update.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());
            updateWorkorderInfoList.add(update);

            WorkorderProcess workorderProcess = globalCommonEventHandler.packageWorkOrderProcess(workorderInfo, null, WorkOrderEventType.TRANSFER_EVENT.getCode()
                    , WorkOrderState.FINISHED.getCode(), globalCommonEventHandler.getSubStateJson(completeStateMap.get(workorderInfo.getId())));
            workorderProcessList.add(workorderProcess);
        }
        workorderInfoService.updateBatchById(updateWorkorderInfoList);
        workorderProcessService.saveBatch(workorderProcessList);
    }

    private void checkParam(WorkOrderEvent<TransmitEventReq, TransferEventRespDto> event) {
        Asserts.notNull(event);
        TransmitEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(event.request().getRequestId()), "已经在处理了");
        Asserts.notNull(request.getWorkOrderId(), "转交工单id不能为空");
        Asserts.notBlank(request.getBelongUserErpSn(), "工单所属用户的ERP员工号不能为空");
        Asserts.notBlank(request.getTransferName(), "转交人姓名不能为空");
        Asserts.notBlank(request.getReceiveName(), "接收人姓名不能为空");
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, WorkOrderContent content) {
        WorkorderProcess workorderProcess = globalCommonEventHandler.createWorkOrderProcess(workorderInfo, content,
                WorkOrderEventType.TRANSFER_EVENT, WorkOrderState.TO_BE_ALLOCATE.getCode(), null);
        workorderProcess.setProcessTitle("工单转让");
        workorderProcessService.save(workorderProcess);
    }

    private void updateWorkOrder(WorkorderInfo workorderInfo, Long userId, TransmitEventReq request, Long ucUserId) {
        WorkorderInfo update = new WorkorderInfo();
        update.setId(workorderInfo.getId());
        update.setBelongUserId(userId);
        update.setExtraInfo(addErpSn(workorderInfo.getExtraInfo(), request, ucUserId));
        update.setStartTime(LocalDateTime.now());
        update.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
        update.setStartTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
        update.setSuspendTag(SuspendTagEnum.NOT_SUSPEND.getCode());

        workorderInfoService.updateById(update);
    }

    private String addErpSn(String extraInfo, TransmitEventReq request, Long ucUserId) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(extraInfo, HealthExtraInfo.class);
        healthExtraInfo.setErpSn(request.getBelongUserErpSn());
        healthExtraInfo.setTransferFlag(1);
        healthExtraInfo.setAcceptorName(request.getReceiveName());
        healthExtraInfo.setAcceptorId(ucUserId);
        return JsonUtils.toJSONString(healthExtraInfo);
    }

    private TransferEventRespDto checkWorkOrderList(WorkorderInfo workorderInfo, Integer isCompleteDoingInvalid) {
        TransferEventRespDto transferEventRespDto = new TransferEventRespDto();

        //完成处理中的失效工单的校验：处理中失效工单完成,处理中工单为空则不校验
        if (isCompleteDoingInvalid == 1 || !WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
            return transferEventRespDto;
        }
        List<DoingInvalidWorkOrderInfo> doingInvalidList = new ArrayList<>();
        if (WorkOrderState.DOING.getCode().equals(workorderInfo.getState())) {
            HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
            //处理中已失效
            if (healthExtraInfo.getIsDoingInvalid() == 1) {
                doingInvalidList.add(ConvertUtils.sourceToTarget(workorderInfo, DoingInvalidWorkOrderInfo.class));
            }
        }

        if (CollectionUtils.isNotEmpty(doingInvalidList)) {
            transferEventRespDto.setTransferStatus(TransferStatusEnum.EXIST_DOING_INVALID.getCode());
            transferEventRespDto.setDoingInvalidIdList(doingInvalidList);
            return transferEventRespDto;
        }
        return transferEventRespDto;
    }

    private WorkOrderContent getWorkOrderContent(TransmitEventReq request) {
        WorkOrderContent workOrderContent = new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount(request.getTransferName());
        workOrderContent.setOperateErpSn(request.getTransferErpSn());
        workOrderContent.setOperateAction(OperateActionEnum.TRANSFER.getCode());
        workOrderContent.setProcessorName(request.getReceiveName());
        String detail = "工单待分配";
        if (StringUtils.isNotBlank(request.getRemark())) {
            detail = detail + "，" + request.getRemark();
        }
        workOrderContent.setDetail(detail);
        return workOrderContent;
    }

}
