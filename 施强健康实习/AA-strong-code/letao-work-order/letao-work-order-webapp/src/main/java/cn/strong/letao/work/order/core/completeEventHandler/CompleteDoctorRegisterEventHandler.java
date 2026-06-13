package cn.strong.letao.work.order.core.completeEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.msg.center.constants.MsgStatusEnum;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.constants.health.StateTagEnum;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.WorkOrderEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.create.DoctorRegisterEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName: CompleteDoctorRegisterEventHandler
 * @Description: 医生注册完成话术已读自动关闭工单事件
 * @Author: yaofeng
 * @create: 2024-07-19 09:20
 **/
@Slf4j
@Component
public class CompleteDoctorRegisterEventHandler extends BaseCompleteEventHandler<DoctorRegisterEventReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public DoctorRegisterEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,DoctorRegisterEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        this.checkParam(event);
        //查询所有医生注册未完成的工单任务
        DoctorRegisterEventReq request = event.request();
        List<WorkorderInfo> workOrderList = workorderInfoService.getWorkOrderByUcDoctorId(request.getExtraInfo().getUcDoctorId(), Sets.newHashSet(WorkOrderState.DOING.getCode(),
                        WorkOrderState.PENDING.getCode(),WorkOrderState.TO_BE_ALLOCATE.getCode()),
                WorkOrderBusinessType.DOCTOR_REGISTER.getCode());
        if (CollectionUtils.isEmpty(workOrderList)){
            log.info("未查询到任何正在处理中的医生注册工单");
            return;
        }
        //解析过滤
        List<WorkorderInfo> workorderInfos = filterAndGetId(request, workOrderList);
        if (CollectionUtils.isEmpty(workorderInfos)){
            log.info("未查询到工单={}",JSON.toJSONString(request));
            return;
        }
        log.info("医生注册完成工单查询到工单={}",JSON.toJSONString(workorderInfos));
        this.updateWorkOrderInfo(workorderInfos);
        for (WorkorderInfo info:workorderInfos){
            // 保存工单流程
            saveWorkOrderProcess(info, request);
            //完成通知消息
            globalCommonEventHandler.sendMessageUpdateStatus(info, MsgStatusEnum.FINISHED.getCode());
        }
        //返回bd工单的id
        Set<Long> ids = workorderInfos.stream().filter(item -> Objects.equals(WorkOrderType.BD_REPLY.getCode(), item.getType())).map(WorkorderInfo::getId)
                .collect(Collectors.toSet());
        event.response(WorkOrderResp.builder().workOrderIds(ids).build());
        eventRecordService.saveBatchEventRecord(workorderInfos, BuriedPointEventType.WORK_ORDER_AUTO_COMPLETE_EVENT, request.getReason());
    }

    private List<WorkorderInfo> filterAndGetId(DoctorRegisterEventReq request, List<WorkorderInfo> workOrderList) {

       List<WorkorderInfo> result = new ArrayList<>();
        for (WorkorderInfo order: workOrderList){
            if (StringUtils.isEmpty(order.getExtraInfo())){
                continue;
            }
            HealthExtraInfo healthExtraInfo = JSON.parseObject(order.getExtraInfo(), HealthExtraInfo.class);
            if (StringUtils.isEquals(healthExtraInfo.getAssistantDoctorGroupId(), request.getExtraInfo().getAssistantDoctorGroupId())){
                result.add(order);
            }
        }
        return result;
    }

    private void checkParam(WorkOrderEvent<DoctorRegisterEventReq, Object> event) {
        Asserts.notNull(event, "医生注册事件不能为空");
        Asserts.notNull(event.request(), "医生注册工单不能为空");
        DoctorRegisterEventReq request = event.request();
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getAssistantDoctorGroupId(), "医生私聊群组id不能为空");
    }

    private void updateWorkOrderInfo(List<WorkorderInfo> workorderInfo) {
        List<WorkorderInfo> updates = workorderInfo.stream().map(item -> {
            WorkorderInfo update = new WorkorderInfo();
            update.setId(item.getId());
            if (Objects.equals(item.getType(),WorkOrderType.BD_REPLY.getCode())){
                //bd工单已完成  健管工单保持处理中
                update.setState(WorkOrderState.FINISHED.getCode());
            }
            if (Objects.equals(item.getType(),WorkOrderType.DA_FOLLOW.getCode())
                    && getState().contains(item.getState())){
                //如果是健管 且状态是待分配或者待处理 也需要完成主状态
                update.setState(WorkOrderState.FINISHED.getCode());
            }
//            update.setStateTag(item.getStateTag());
            //异步处理健管痕迹标签
            asyncDealStateTag(item);
            update.setCompleteTime(LocalDateTime.now());
            update.setDuration(Duration.between(item.getStartTime(), LocalDateTime.now()).getSeconds());
            return update;
        }).collect(Collectors.toList());
        workorderInfoService.updateBatchById(updates);
    }

    private void asyncDealStateTag(WorkorderInfo workorderInfo) {
        if (Objects.equals(workorderInfo.getType(),WorkOrderType.DA_FOLLOW.getCode())){
            workorderInfo.setStateTag(StateTagEnum.AUTO_COMPLETE.getCode());
            globalCommonEventHandler.asyncSetStateTagWithHasWorkRecord(workorderInfo.getId());
        }
    }

    private void saveWorkOrderProcess(WorkorderInfo workorderInfo, DoctorRegisterEventReq request) {
        String processTitle = getProcessTitle(workorderInfo);
        WorkOrderContent workOrderContent = getWorkOrderContent(request.getContent(), workorderInfo);
        globalCommonEventHandler.saveWorkOrderProcess(workorderInfo, workOrderContent,
                WorkOrderEventType.COMPLETE_EVENT,
                WorkOrderState.FINISHED, processTitle);
    }

    private String getProcessTitle(WorkorderInfo workorderInfo) {
        //销售工单
        if (WorkOrderType.BD_REPLY.getCode().equals(workorderInfo.getType())
                && WorkOrderBusinessType.DOCTOR_REGISTER.getCode().equals(workorderInfo.getBusinessType())) {
            return ProcessTitleConstant.BD_PRIVATE_COMPLETE;
        }
        //医助工单
        if (WorkOrderType.DA_FOLLOW.getCode().equals(workorderInfo.getType())) {
            return ProcessTitleConstant.ASSISTANT_COMPLETE;
        }
        return "";
    }

    @Override
    WorkOrderContent getWorkOrderContent(WorkOrderContent content, WorkorderInfo workorderInfo) {
        HealthExtraInfo healthExtraInfo = JsonUtils.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        if (content == null) {
            content = new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setOperateAccount(healthExtraInfo.getAcceptorName());
        content.setOperateErpSn(healthExtraInfo.getErpSn());
        content.setOperateAction(OperateActionEnum.COMPLETE.getCode());
        content.setProcessorName("-");
        content.setDetail("医生注册工单已完成");
        return content;
    }

    private List<Integer> getState(){
        return Arrays.asList(WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderState.PENDING.getCode());
    }
}
