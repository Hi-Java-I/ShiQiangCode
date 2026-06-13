package cn.strong.letao.work.order.core.transfer;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.constants.health.AssistantChangeTypeEnum;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.BuildRecordCreateEventHandler;
import cn.strong.letao.work.order.facade.UserSelectFacade;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.base.HealthExtraInfo;
import cn.strong.letao.work.order.model.request.transfer.StatusChangeEventReq;
import cn.strong.letao.work.order.service.WorkorderInfoService;
import cn.strong.user.account.common.model.CommonUserInfo;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Api("状态切换事件处理器")
@Component
public class StatusChangeEventHandler extends CommonTransferEventHandler<StatusChangeEventReq, Object> {

    @Resource
    private WorkorderInfoService workorderInfoService;
    @Resource
    private BuildRecordCreateEventHandler buildRecordCreateEventHandler;
    @Resource
    private UserSelectFacade userSelectFacade;

    @Override
    public StatusChangeEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, StatusChangeEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<StatusChangeEventReq, Object> event) {
        Asserts.notNull(event);
        StatusChangeEventReq request = event.request();
        Asserts.notNull(request);
        Asserts.notNull(request.getBelongUserId());
        Asserts.notNull(request.getChangeType());
        Asserts.notNull(request.getBelongUserErpSn());
        List<WorkorderInfo> workOrderInfoList = new ArrayList<>();
        Integer state = 0;
        String erpSn = request.getBelongUserErpSn();
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpSn);
        if (AssistantChangeTypeEnum.AT_REST.getCode().equals(request.getChangeType())) {
            state = WorkOrderState.TO_BE_ALLOCATE.getCode();
            //查询工单归属人的列表，待处理
            //工单变为待分配状态，归属人为默认值，分配时间为默认值
            workOrderInfoList = workorderInfoService.getWorkOrderByBelongUser(userInfo.getUserId(), WorkOrderState.PENDING.getCode(), WorkOrderType.DA_FOLLOW.getCode());
            if (CollectionUtils.isNotEmpty(workOrderInfoList)) {
                List<WorkorderInfo> upWorkOrderInfoList = new ArrayList<>();
                for (WorkorderInfo workorderInfo : workOrderInfoList) {
                    WorkorderInfo upWorkOrderInfo = new WorkorderInfo();
                    upWorkOrderInfo.setId(workorderInfo.getId());
                    upWorkOrderInfo.setState(state);
                    upWorkOrderInfo.setStartTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
                    upWorkOrderInfo.setBelongUserId(0L);
                    if(StringUtils.isNotBlank(workorderInfo.getExtraInfo())){
                        HealthExtraInfo healthExtraInfo=JsonUtils.parseObject(workorderInfo.getExtraInfo(),HealthExtraInfo.class);
                        healthExtraInfo.setErpSn(null);
                        healthExtraInfo.setAcceptorId(null);
                        healthExtraInfo.setAcceptorName(null);
                        upWorkOrderInfo.setExtraInfo(JsonUtils.toJSONString(healthExtraInfo));
                    }
                    upWorkOrderInfoList.add(upWorkOrderInfo);
                }
                workorderInfoService.updateBatchById(upWorkOrderInfoList);
            }
            buildRecordCreateEventHandler.saveWorkOrderProcessBatch(workOrderInfoList,
                    WorkOrderEventType.STATUS_CHANGE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        } else if (AssistantChangeTypeEnum.ON_DUTY.getCode().equals(request.getChangeType())) {
            state = WorkOrderState.PENDING.getCode();
            //1.查询租户为1，工单类型待分配，归属人为该用户
            //2.分配工单给该用户，状态变更，分配时间增加
            workOrderInfoList = workorderInfoService.getWorkOrderByBelongUser(userInfo.getUserId(), WorkOrderState.TO_BE_ALLOCATE.getCode(), WorkOrderType.DA_FOLLOW.getCode());
            if (CollectionUtils.isNotEmpty(workOrderInfoList)) {
                List<WorkorderInfo> upWorkOrderInfoList = new ArrayList<>();
                LocalDateTime localDateTime = LocalDateTime.now();
                for (WorkorderInfo workorderInfo : workOrderInfoList) {
                    WorkorderInfo upWorkOrderInfo = new WorkorderInfo();
                    upWorkOrderInfo.setId(workorderInfo.getId());
                    upWorkOrderInfo.setState(state);
                    upWorkOrderInfo.setStartTime(localDateTime);
                    upWorkOrderInfoList.add(upWorkOrderInfo);
                }
                workorderInfoService.updateBatchById(upWorkOrderInfoList);
            }
            buildRecordCreateEventHandler.saveWorkOrderProcessBatch(workOrderInfoList,
                    WorkOrderEventType.STATUS_CHANGE_EVENT, WorkOrderState.PENDING);
        }
    }
}
