package cn.strong.letao.work.order.core.createEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderState;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.create.SignForCreateEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * @author wangjie
 * 2023/7/1 17:02
 */
@Api("签收工单创建")
@Component
@Slf4j
public class SignForCreateEventHandler extends CreateEventHandler<SignForCreateEventReq,Object>{

    @Override
    public SignForCreateEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,SignForCreateEventReq.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<SignForCreateEventReq, Object> event) {
        checkParam(event);
        SignForCreateEventReq request=event.request();
        //查询签收工单数量
        long signForCount=querySignForWorkOrderInfo(request);
        if(signForCount>0){
            return;
        }
        //生成工单
        WorkorderInfo workOrderInfo=createHealthWorkOrder(WorkOrderBusinessType.SIGN_FOR.getCode(),request.getSource(),request.getTitle(),
                request.getPriority(),request.getRemark(),request.getExtraInfo(),request.getRequestId());
        //保存工单流程
        saveWorkOrderProcess(workOrderInfo, addWorkOrderLog(event.request().getContent()),
                WorkOrderEventType.SIGN_FOR_CREATE_EVENT, WorkOrderState.TO_BE_ALLOCATE);
        // 触发埋点事件
        savePointEvent(workOrderInfo, request.getReason());
    }

    private long querySignForWorkOrderInfo(SignForCreateEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper=new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucDoctorId",request.getExtraInfo().getUcDoctorId());
        queryWrapper.eq("extra_info_ucPatientId",request.getExtraInfo().getUcPatientId());
        queryWrapper.eq("extra_info->'$.serialNumber'",request.getExtraInfo().getSerialNumber());
        queryWrapper.eq("extra_info->'$.signForDate'",request.getExtraInfo().getSignForDate());
        queryWrapper.eq("business_type",WorkOrderBusinessType.SIGN_FOR.getCode());
        return workorderInfoService.count(queryWrapper);
    }

    private void checkParam(WorkOrderEvent<SignForCreateEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        SignForCreateEventReq request=event.request();
        Asserts.notNull(event.request(),"签收工单参数不能为空");
        Asserts.notNull(request.getExtraInfo().getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getExtraInfo().getDoctorId(), "医生id不能为空");
        Asserts.notNull(request.getExtraInfo().getPatientId(), "患者id信息不能为空");
        Asserts.notNull(request.getExtraInfo().getSerialNumber(), "处方编号不能为空");
        Asserts.notNull(request.getExtraInfo().getSignForDate(), "签收日期不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"签收工单创建已经处理过了");
    }
}
