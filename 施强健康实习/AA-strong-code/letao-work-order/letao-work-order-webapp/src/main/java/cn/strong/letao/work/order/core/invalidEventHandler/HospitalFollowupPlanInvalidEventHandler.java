package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.CollectionUtils;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.BuriedPointEventType;
import cn.strong.letao.work.order.constants.SecondStateEnum;
import cn.strong.letao.work.order.constants.TenantIdEnum;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.EffectivenessEvalInvalidEventReq;
import cn.strong.letao.work.order.model.request.invalid.FollowingPushCompletedEventReq;
import cn.strong.letao.work.order.model.request.invalid.HospitalFollowInvalidEventReq;
import cn.strong.permission.enums.IsDeleteEnum;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author xck
 * 2025/7/7 15:57
 * 失效场景
 * 1.售后
 */
@Api("随访任务失效")
@Component
public class HospitalFollowupPlanInvalidEventHandler extends InvalidCommonEventHandler<HospitalFollowInvalidEventReq,Object> {

    @Override
    public HospitalFollowInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request,HospitalFollowInvalidEventReq.class);
    }

    @Override
    public void handle(WorkOrderEvent<HospitalFollowInvalidEventReq, Object> event) {
        checkParam(event);
        HospitalFollowInvalidEventReq request = event.request();
        List<WorkorderInfo> workOrderInfoList = queryHospitalFollowupWorkOrder(request);
        assistantCommonInvalidDeal(workOrderInfoList, WorkOrderEventType.HOSPITAL_FOLLOW_UP_INVALID_EVENT);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, request.getReason()));
    }

    private void checkParam(WorkOrderEvent<HospitalFollowInvalidEventReq, Object> event) {
        Asserts.notNull(event,"事件不能为空");
        HospitalFollowInvalidEventReq request = event.request();
        Asserts.notNull(request,"请求参数不能为空");
        Asserts.notNull(request.getPatientPlanId(),"随访计划id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()),"已经在处理了");
    }

    private List<WorkorderInfo> queryHospitalFollowupWorkOrder(HospitalFollowInvalidEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", request.getUcPatientId());
        queryWrapper.eq("business_type", WorkOrderBusinessType.HOSPITAL_FOLLOW_UP.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        queryWrapper.eq("extra_info->'$.patientPlanId'",request.getPatientPlanId());
        return workorderInfoService.list(queryWrapper);
    }
}
