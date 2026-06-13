package cn.strong.letao.work.order.core.transfer;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.OperateActionEnum;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.health.TransferStatusEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.request.transfer.TransferEventReq;
import cn.strong.letao.work.order.model.response.healthResponse.DoingInvalidWorkOrderInfo;
import cn.strong.letao.work.order.model.response.healthResponse.TransferEventRespDto;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.ConvertUtils;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 转让事件处理器
 */
@Component
@Slf4j
public class TransferEventHandler extends CommonTransferEventHandler<TransferEventReq,TransferEventRespDto>{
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
    public TransferEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, TransferEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<TransferEventReq,TransferEventRespDto> event) {
        checkParam(event);
        TransferEventReq request = event.request();
        event.response();
        List<WorkorderInfo> workorderInfoList=workorderInfoService.getByIds(request.getWorkOrderIdList());
        TransferEventRespDto transferEventRespDto=checkWorkOrderList(request.getWorkOrderIdList(),workorderInfoList,request.getIsCompleteDoingInvalid());
        event.response(transferEventRespDto);

        if(TransferStatusEnum.EXIST_DOING_INVALID.getCode().equals(transferEventRespDto.getTransferStatus())){
            return;
        }
        //处理中失效 -变成已完成
        List<WorkorderInfo> doingInvalidList=completeDoingInvalidList(request.getCompleteStateMap(),workorderInfoList);
        //处理正常转让的工单
        List<WorkorderInfo> transferList = dealTransferList(workorderInfoList,doingInvalidList,event);

        List<BusinessEventRecordReq> doingInvalid = createBusinessEventRecordReqList(doingInvalidList, BuriedPointEventType.WORK_ORDER_COMPLETE_EVENT, request.getReason());
        List<BusinessEventRecordReq> transfer = createBusinessEventRecordReqList(transferList, BuriedPointEventType.WORK_ORDER_TRANSFER, request.getReason());
        doingInvalid.addAll(transfer);
        log.info("转让工单信息===>{}", JSONObject.toJSONString(transfer));
        eventRecordService.saveBatchEventRecord(doingInvalid);
    }

    private List<WorkorderInfo> dealTransferList(List<WorkorderInfo> workorderInfoList, List<WorkorderInfo> doingInvalidList,WorkOrderEvent<TransferEventReq,TransferEventRespDto> event) {
        TransferEventReq request = event.request();
        if(CollectionUtils.isEmpty(workorderInfoList)){
            return new ArrayList<>();
        }
        //过滤 排除处理中失效的工单,失效工单
        List<Long> doingInvalidIdList=doingInvalidList.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        List<WorkorderInfo> transferList=workorderInfoList.stream().filter(
                info->!doingInvalidIdList.contains(info.getId()) && !WorkOrderState.INVALID.getCode().equals(info.getState())).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(transferList)){
            return new ArrayList<>();
        }
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(request.getBelongUserErpSn());
        //更新工单状态 -并返回
        Integer state=saveWorkOrderBatch(transferList,userInfo.getUserId(),request,request.getBelongUserId());
        WorkOrderContent content=getWorkOrderContent(request,state);
        //保存工单过程
        saveWorkOrderProcess(transferList,content,state);
        setTransferResponse(transferList,doingInvalidList,event.response());
        return transferList;
    }

    private void setTransferResponse(List<WorkorderInfo> transferList,List<WorkorderInfo> doingInvalidList,TransferEventRespDto transferEventRespDto) {
        List<Long> workOrderIdList=transferList.stream().map(WorkorderInfo::getId).collect(Collectors.toList());
        transferEventRespDto.setSuccessIdList(workOrderIdList);
        transferEventRespDto.setDoingInvalidIdList(ConvertUtils.sourceToTarget(doingInvalidList,DoingInvalidWorkOrderInfo.class));
    }

    private List<WorkorderInfo> completeDoingInvalidList(Map<Long,Integer> completeStateMap, List<WorkorderInfo> workorderInfoList) {
        //完成 处理中失效的工单
        if (CollectionUtils.isEmpty(workorderInfoList)){
            return new ArrayList<>();
        }
        List<WorkorderInfo> doingInvalidList=new ArrayList<>();
        workorderInfoList.forEach(workorderInfo -> {
            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
            //处理中已失效
            if(WorkOrderState.DOING.getCode().equals(workorderInfo.getState()) && healthExtraInfo.getIsDoingInvalid()==1){
                doingInvalidList.add(workorderInfo);
            }
        });
        if(CollectionUtils.isEmpty(doingInvalidList)){
            return new ArrayList<>();
        }
        //批量完成工单
        completeBatch(completeStateMap,doingInvalidList);
        return doingInvalidList;
    }

    private void completeBatch(Map<Long,Integer> completeStateMap, List<WorkorderInfo> doingInvalidList) {
        if (Objects.isNull(completeStateMap)) {
            completeStateMap = Maps.newHashMap();
        }
        List<WorkorderInfo> updateWorkorderInfoList=new ArrayList<>();
        List<WorkorderProcess> workorderProcessList=new ArrayList<>();
        for(WorkorderInfo workorderInfo:doingInvalidList){
            WorkorderInfo update = new WorkorderInfo();
            update.setId(workorderInfo.getId());
            update.setState(WorkOrderState.FINISHED.getCode());
            update.setSubState(globalCommonEventHandler.getSubStateJson(completeStateMap.get(workorderInfo.getId())));
            update.setCompleteTime(LocalDateTime.now());
            update.setDuration(Duration.between(workorderInfo.getStartTime(), LocalDateTime.now()).getSeconds());
            updateWorkorderInfoList.add(update);

            WorkorderProcess workorderProcess=globalCommonEventHandler.packageWorkOrderProcess(workorderInfo,null,WorkOrderEventType.TRANSFER_EVENT.getCode()
                    ,WorkOrderState.FINISHED.getCode(),globalCommonEventHandler.getSubStateJson(completeStateMap.get(workorderInfo.getId())));
            workorderProcessList.add(workorderProcess);
        }
        workorderInfoService.updateBatchById(updateWorkorderInfoList);
        workorderProcessService.saveBatch(workorderProcessList);
    }

    private void checkParam(WorkOrderEvent<TransferEventReq, TransferEventRespDto> event) {
        Asserts.notNull(event);
        TransferEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(event.request().getRequestId()),"已经在处理了");
        Asserts.notEmpty(request.getWorkOrderIdList(),"转交工单id列表不能为空");
        Asserts.notNull(request.getBelongUserId());
        Asserts.notBlank(request.getBelongUserErpSn(),"工单所属用户的ERP员工号不能为空");
        Asserts.notBlank(request.getTransferName(),"转交人姓名不能为空");
        Asserts.notBlank(request.getReceiveName(),"接收人姓名不能为空");
    }

    private void saveWorkOrderProcess(List<WorkorderInfo> workorderInfoList,WorkOrderContent content,Integer state){
        List<WorkorderProcess> workorderProcessList=new ArrayList<>();

        workorderInfoList.forEach(workorderInfo -> {
            WorkorderProcess workorderProcess=globalCommonEventHandler.createWorkOrderProcess(workorderInfo,content,
                    WorkOrderEventType.TRANSFER_EVENT, state,null);
            workorderProcess.setProcessTitle("工单转让");
            workorderProcessList.add(workorderProcess);
        });
        workorderProcessService.saveBatch(workorderProcessList);
    }

    private Integer saveWorkOrderBatch(List<WorkorderInfo> workorderInfoList,Long userId,TransferEventReq request,Long ucUserId) {
        List<WorkorderInfo> updateList=new ArrayList<>();

        for(WorkorderInfo workorderInfo:workorderInfoList){
            WorkorderInfo update = new WorkorderInfo();
            update.setId(workorderInfo.getId());
            update.setBelongUserId(userId);
            update.setExtraInfo(addErpSn(workorderInfo.getExtraInfo(),request,ucUserId));
            update.setStartTime(LocalDateTime.now());
            if(request.getOnDutyType() == 1){
                update.setState(WorkOrderState.TO_BE_ALLOCATE.getCode());
                update.setStartTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
            }else {
                update.setState(WorkOrderState.PENDING.getCode());
            }
            updateList.add(update);
        }
        workorderInfoService.updateBatchById(updateList);
        return updateList.get(0).getState();
    }

    private String addErpSn(String extraInfo, TransferEventReq request,Long ucUserId) {
        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(extraInfo,HealthExtraInfo.class);
        healthExtraInfo.setErpSn(request.getBelongUserErpSn());
        healthExtraInfo.setTransferFlag(1);
        healthExtraInfo.setAcceptorName(request.getReceiveName());
        healthExtraInfo.setAcceptorId(ucUserId);
        return JsonUtils.toJSONString(healthExtraInfo);
    }

    private TransferEventRespDto checkWorkOrderList(List<Long> workOrderIdList, List<WorkorderInfo> workorderInfoList,Integer isCompleteDoingInvalid) {
        //检查工单是否存在
        checkWorkOrderExist(workOrderIdList,workorderInfoList);

        TransferEventRespDto transferEventRespDto=new TransferEventRespDto();
        //根据状态分组
        Map<Integer,List<WorkorderInfo>> workOrderInfoMap=workorderInfoList.stream().collect(Collectors.groupingBy(WorkorderInfo::getState));
        //判断工单是否失效
        if(CollectionUtils.isNotEmpty(workOrderInfoMap.get(WorkOrderState.INVALID.getCode()))){
            List<Long> invalidList=workOrderInfoMap.get(WorkOrderState.INVALID.getCode()).stream().map(WorkorderInfo::getId).collect(Collectors.toList());
            transferEventRespDto.setFailIdList(invalidList);
        }

        //完成处理中的失效工单的校验：处理中失效工单完成,处理中工单为空则不校验
        if(isCompleteDoingInvalid==1 || CollectionUtils.isEmpty(workOrderInfoMap.get(WorkOrderState.DOING.getCode()))){
            return transferEventRespDto;
        }
        List<DoingInvalidWorkOrderInfo> doingInvalidList=new ArrayList<>();
        workOrderInfoMap.get(WorkOrderState.DOING.getCode()).forEach(workorderInfo -> {
            HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
            //处理中已失效
            if(healthExtraInfo.getIsDoingInvalid()==1){
                doingInvalidList.add(ConvertUtils.sourceToTarget(workorderInfo,DoingInvalidWorkOrderInfo.class));
            }
        });

        if (CollectionUtils.isNotEmpty(doingInvalidList)) {
            transferEventRespDto.setTransferStatus(TransferStatusEnum.EXIST_DOING_INVALID.getCode());
            transferEventRespDto.setDoingInvalidIdList(doingInvalidList);
            return transferEventRespDto;
        }
        return transferEventRespDto;
    }

    private void checkWorkOrderExist(List<Long> workOrderIdList, List<WorkorderInfo> workorderInfoList) {
        if(CollectionUtils.isEmpty(workorderInfoList)){
            Asserts.isTrue(false,"根据工单id列表,未找到工单");
        }
        Set<Long> idSet=workorderInfoList.stream().map(WorkorderInfo::getId).collect(Collectors.toSet());
        workOrderIdList.forEach(id-> Asserts.isTrue(idSet.contains(id),"未找到工单，workOrderId=" + id));
    }

    private WorkOrderContent getWorkOrderContent(TransferEventReq request,Integer workOrderState) {
        WorkOrderContent workOrderContent=new WorkOrderContent();
        workOrderContent.setOperateTime(new Date());
        workOrderContent.setOperateAccount(request.getTransferName());
        workOrderContent.setOperateAction(OperateActionEnum.TRANSFER.getCode());
        workOrderContent.setProcessorName(request.getReceiveName());
        String detail="";
        if(WorkOrderState.TO_BE_ALLOCATE.getCode().equals(workOrderState)){
            detail="工单待分配";
        }
        if(WorkOrderState.PENDING.getCode().equals(workOrderState)){
            detail="工单待处理";
        }
        if(StringUtils.isNotBlank(request.getRemark())){
            detail=detail+"，"+request.getRemark();
        }
        workOrderContent.setDetail(detail);
        return workOrderContent;
    }

    private List<BusinessEventRecordReq> createBusinessEventRecordReqList(List<WorkorderInfo> workorderInfos, BuriedPointEventType eventType, String eventReason) {
        if (CollectionUtils.isEmpty(workorderInfos)) {
            return new ArrayList<>();
        }
        List<BusinessEventRecordReq> businessEventRecordReqs = new ArrayList<>();
        List<WorkorderInfo> byIds = workorderInfoService.getByIds(workorderInfos.stream().map(WorkorderInfo::getId).collect(Collectors.toList()));
        for (WorkorderInfo workorderInfo : byIds) {
            BusinessEventRecordReq businessEventRecordReq = eventRecordService.initRequestParam(workorderInfo);
            businessEventRecordReq.setEventType(eventType.getCode());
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
