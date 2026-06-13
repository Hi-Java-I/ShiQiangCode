package cn.strong.letao.work.order.core.transfer;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.config.ProcessTitleConstant;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.GlobalCommonEventHandler;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.remote.HealthDoctorAssistantClient;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.WorkorderProcess;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.base.WorkOrderContent;
import cn.strong.letao.work.order.model.request.transfer.SaleChangeEventReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import cn.strong.letao.work.order.service.EventRecordService;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.letao.work.order.service.WorkorderProcessService;
import cn.strong.letao.work.order.utils.WorkOrderUtils;
import cn.strong.spring.transaction.ActionExecuteState;
import cn.strong.spring.transaction.PostActionTransactionSynchronizationHandler;
import cn.strong.user.account.common.model.CommonUserInfo;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import javax.annotation.Resource;
import java.util.*;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * 销售换绑事件处理器
 */
@Component
@Slf4j
public class SaleChangeEventHandler extends CommonTransferEventHandler<SaleChangeEventReq, Object> {
    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private GlobalCommonEventHandler globalCommonEventHandler;
    @Resource
    UserSelectFacade userSelectFacade;
    @Resource
    WorkorderProcessService workorderProcessService;
    @Resource
    private HealthDoctorAssistantClient healthDoctorAssistantClient;
    @Resource
    private PostActionTransactionSynchronizationHandler transactionSynchronizationHandler;
    @Resource
    private EventRecordService eventRecordService;

    @Override
    public SaleChangeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, SaleChangeEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<SaleChangeEventReq, Object> event) {
        checkParam(event);
        SaleChangeEventReq reqDto = event.request();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(reqDto.getBelongUserErpSn());
        Set<Integer> stateSet = getStateSet();
        //查询,待处理,处理中 的工单
        List<WorkorderInfo> workOrderInfoList =
                workorderInfoService.getWorkOrderByPendingState(userInfo.getUserId(), reqDto.getTenantId(), stateSet, reqDto.getDoctorIdList());
        globalCommonEventHandler.invalidWorkOrderBatchWithExtraInfo(workOrderInfoList, SecondStateEnum.CONDITION_INVALID.getCode(), WorkOrderEventType.SALE_CHANGE_EVENT);
        globalCommonEventHandler.bdWorkOrderInvalidNoticeHealth(workOrderInfoList);

        // 失效关联的待办任务
        workOrderInfoList.stream()
                .filter(info -> Arrays.asList(WorkOrderType.BD_REPLY.getCode(), WorkOrderType.AGENT.getCode()).contains(info.getType()))
                .forEach(globalCommonEventHandler::invalidRelatedTodoTask);
        eventRecordService.saveBatchEventRecord(workOrderInfoList, BuriedPointEventType.WORK_ORDER_INVALID_EVENT, event.request().getReason());
        //医生注册工单 需要为新绑定的BD 重新生成一份工单
        if (Objects.nonNull(reqDto.getNewBelongUserId())) {
            this.retryCreateWorkOrder(event, workOrderInfoList);
            log.info("bd换绑后返回体={}", JSON.toJSONString(event));
        }

    }

    private void retryCreateWorkOrder(WorkOrderEvent<SaleChangeEventReq, Object> event, List<WorkorderInfo> workOrderInfoList) {
        Optional<WorkorderInfo> option = workOrderInfoList.stream().filter(item -> Objects.equals(WorkOrderBusinessType.DOCTOR_REGISTER.getCode(),
                item.getBusinessType())).findFirst();
        if (!option.isPresent()) {
            log.info("未查询到需要重新生成的医生注册工单");
            return;
        }
        WorkorderInfo workorderInfo = option.get();
        SaleChangeEventReq request = event.request();
        CommonUserInfo commonUserInfo = userSelectFacade.selectUserInfoByErpStaffSn(request.getNewBelongUserErpSn());
        log.info("bd换绑事件根据erpid查询用户中心id param={},result={}",JSON.toJSONString(request.getNewBelongUserErpSn()),JSON.toJSONString(commonUserInfo));
        workorderInfo.setBelongUserId(commonUserInfo.getUserId());
        workorderInfo.setState(WorkOrderState.PENDING.getCode());
        workorderInfo.setParentId(workorderInfo.getId());
        workorderInfo.setId(null);
        HealthExtraInfo extraInfo = JSON.parseObject(workorderInfo.getExtraInfo(), HealthExtraInfo.class);
        extraInfo.setErpSn(request.getNewBelongUserErpSn());
        extraInfo.setRequestId(IdWorker.getId());
        extraInfo.setParentWorkOrderId(workorderInfo.getId());
        extraInfo.setUcBDName(request.getNewBelongUserName());
        extraInfo.setUcBDId(request.getNewBelongUserId());
        workorderInfo.setExtraInfo(JSON.toJSONString(extraInfo));
        workorderInfo.setDealTime(MIN_LOCAL_DATE_TIME);
        workorderInfoService.save(workorderInfo);
        //保存工单流程
        saveWorkOrderProcess(workorderInfo, JsonUtils.toJSONString(createWorkOrderLog(null, request.getNewBelongUserName())), WorkOrderEventType.DOCTOR_REGISTER_BD_EVENT, WorkOrderState.PENDING);
        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workorderInfo.getId()))
                .workOrderBusinessTypes(Collections.singleton(workorderInfo.getBusinessType())).build());
        //为新bd生成代办 等待事务结束
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            transactionSynchronizationHandler.addAction(() -> healthDoctorAssistantClient.create(WorkOrderBusinessType.DOCTOR_REGISTER, workorderInfo.getId().toString())
                    , ActionExecuteState.WHEN_COMMITTED);
        }
    }

    private void checkParam(WorkOrderEvent<SaleChangeEventReq, Object> event) {
        Asserts.notNull(event.request(), "销售换绑参数不能为空");
        Asserts.notNull(event.request().getBelongUserErpSn(), "销售erp号不能为空");
        Asserts.notNull(event.request().getBelongUserId(), "销售用户id不能为空");
    }

    private Set<Integer> getStateSet() {
        Set<Integer> stateSet = new HashSet<>();
        stateSet.add(WorkOrderState.PENDING.getCode());
        stateSet.add(WorkOrderState.DOING.getCode());
        return stateSet;
    }


    /**
     * 保存工单流程--医助工单
     *
     * @param info       工单信息
     * @param content    工单内容
     * @param eventType  事件类型
     * @param eventState 事件状态
     */
    public void saveWorkOrderProcess(WorkorderInfo info, String content,
                                     WorkOrderEventType eventType, WorkOrderState eventState) {
        WorkorderProcess process = new WorkorderProcess();
        process.setWorkorderId(info.getId());
        process.setWorkorderType(info.getType());
        process.setProcessEventType(eventType.getCode());
        process.setProcessState(eventState.getCode());
        process.setProcessTitle(info.getTitle());
        process.setUserInfo("{}");
        process.setContent(content);
        process.setSubState(info.getSubState());
        process.setProcessTitle(ProcessTitleConstant.ASSISTANT_COMMON_CREATE);
        workorderProcessService.save(process);
    }

    WorkOrderContent createWorkOrderLog(WorkOrderContent content, String bdName) {
        if (content == null) {
            content = new WorkOrderContent();
        }
        content.setOperateTime(new Date());
        content.setProcessorName(bdName);
        content.setOperateAction(OperateActionEnum.CREATE_BD.getCode());
        content.setDetail("BD工单待处理");
        content.setOperateAccount("系统");
        return content;
    }
}
