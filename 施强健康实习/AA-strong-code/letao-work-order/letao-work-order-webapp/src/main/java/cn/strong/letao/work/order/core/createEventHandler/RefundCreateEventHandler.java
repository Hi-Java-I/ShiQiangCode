package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.RefundCreateEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * @author wj
 */
@Deprecated
@Api("退款工单创建")
@Component
@Slf4j
public class RefundCreateEventHandler extends CreateEventHandler<RefundCreateEventReq,Object>{
    @Override
    public RefundCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,RefundCreateEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<RefundCreateEventReq, Object> event) {
        checkParam(event);
        RefundCreateEventReq request=event.request();
        //根据处方编号 未完成的退款工单
        WorkorderInfo workorderInfo=getWorkOrderBySerialNumber(request.getExtraInfo().getSerialNumber());
        if(workorderInfo!=null){
            log.info("退款工单已创建,售后单编号:"+request.getExtraInfo().getSerialNumber());
            return;
        }
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.REFUND.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.REFUND_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workorderInfo, request.getReason());
    }

    public WorkorderInfo getWorkOrderBySerialNumber(String serialNumber) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("business_type",WorkOrderBusinessType.REFUND.getCode());
        queryWrapper.eq("is_deleted", IsDeleteEnum.NOT_DELETE.getCode());
        queryWrapper.eq("tenant_id", TenantIdEnum.STRONG_HEALTH.getCode());
        queryWrapper.in("state",globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("extra_info->'$.serialNumber'", serialNumber);
        queryWrapper.last("limit 1");
        return workorderInfoService.getOne(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<RefundCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        RefundCreateEventReq request=event.request();
        Asserts.notNull(event.request(),"参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getSerialNumber(), "处方编号不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"事件已经处理过了");
    }
}
