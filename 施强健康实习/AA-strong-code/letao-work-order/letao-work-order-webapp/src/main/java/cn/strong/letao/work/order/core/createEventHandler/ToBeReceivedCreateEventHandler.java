package cn.strong.letao.work.order.core.createEventHandler;

import cn.hutool.core.util.BooleanUtil;
import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.ToBeReceivedCreateEventReq;
import cn.strong.letao.work.order.model.request.eventTrace.BusinessEventRecordReq;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderResp;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * @author wj
 */
@Api("待接诊")
@Component
@Slf4j
public class ToBeReceivedCreateEventHandler extends CreateEventHandler<ToBeReceivedCreateEventReq,Object>{
    @Override
    public ToBeReceivedCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,ToBeReceivedCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<ToBeReceivedCreateEventReq, Object> event) {
        if (BooleanUtil.isTrue(workOrderDelFlag)) {
            throw new UnsupportedOperationException("暂不支持该待接诊（健管工单）创建事件");
        }
        checkParam(event);
        ToBeReceivedCreateEventReq request=event.request();
        //查询 医生-患者，未完成的，待接诊工单，
        WorkorderInfo workorderInfo=queryToBeReceived(request.getExtraInfo().getUcDoctorId(),request.getExtraInfo().getUcPatientId(),globalCommonEventHandler.getNoCompleteState());
        if(workorderInfo!=null){
            log.info("待接诊工单已存在,不再生成工单");
            return;
        }
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.WAIT_RECEIVE.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.TO_BE_RECEIVED_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);

        event.response(WorkOrderResp.builder().workOrderIds(Collections.singleton(workOrderInfo.getId())).build());
        // 触发埋点事件
        savePointEvent(workOrderInfo, request.getReason());
    }

    public WorkorderInfo queryToBeReceived(Long ucDoctorId, Long ucPatientId, Set<Integer> stateSet) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type",WorkOrderBusinessType.WAIT_RECEIVE.getCode());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.eq("extra_info_ucPatientId", ucPatientId);
        queryWrapper.eq("extra_info_ucDoctorId", ucDoctorId);
        queryWrapper.in("state",stateSet);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<ToBeReceivedCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        ToBeReceivedCreateEventReq request=event.request();
        Asserts.notNull(event.request(),"待接诊创建事件参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"待接诊创建事件已经处理过了");
    }
}
