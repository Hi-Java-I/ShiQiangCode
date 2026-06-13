package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.WorkOrderBusinessType;
import cn.strong.letao.work.order.constants.WorkOrderEventType;
import cn.strong.letao.work.order.constants.WorkOrderType;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.EffectivenessEvalInvalidEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @author Mars
 * @date 2024/4/24 10:58
 */
@Api("疗效判定（新）失效")
@Component
public class EffectivenessEvalInvalidEventHandler extends InvalidCommonEventHandler<EffectivenessEvalInvalidEventReq, Object> {

    @Override
    public EffectivenessEvalInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, EffectivenessEvalInvalidEventReq.class);
    }

    private void checkParam(WorkOrderEvent<EffectivenessEvalInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        EffectivenessEvalInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getPrescriptionId(), "处方id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<EffectivenessEvalInvalidEventReq, Object> event) {
        checkParam(event);
        EffectivenessEvalInvalidEventReq request = event.request();
        List<WorkorderInfo> workOrderInfoList = queryEffectivenessEvalWorkOrder(request);
        assistantCommonInvalidDeal(workOrderInfoList, WorkOrderEventType.EFFECTIVENESS_EVAL_INVALID_EVENT);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, request.getReason()));
    }

    private List<WorkorderInfo> queryEffectivenessEvalWorkOrder(EffectivenessEvalInvalidEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucDoctorId", request.getUcDoctorId());
        queryWrapper.eq("extra_info_ucPatientId", request.getUcPatientId());
        queryWrapper.eq("business_type", WorkOrderBusinessType.EFFECTIVENESS_EVAL.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        return workorderInfoService.list(queryWrapper);
    }

}
