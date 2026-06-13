package cn.strong.letao.work.order.core.invalidEventHandler;

import cn.strong.common.utils.Asserts;
import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.order.constants.*;
import cn.strong.letao.work.order.core.WorkOrderEvent;
import cn.strong.letao.work.order.core.createEventHandler.ToAddFollowupDateCreateEventHandler;
import cn.strong.letao.work.order.model.WorkorderInfo;
import cn.strong.letao.work.order.model.request.invalid.DaFollowInvalidEventReq;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.Api;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * @author Mars
 * @date 2024/4/24 10:58
 */
@Api("待添加复诊日期失效")
@Component
public class ToAddFollowupDateInvalidEventHandler extends InvalidCommonEventHandler<DaFollowInvalidEventReq, Object> {

    @Override
    public DaFollowInvalidEventReq parseRequest(String request) {
        return JsonUtils.parseObject(request, DaFollowInvalidEventReq.class);
    }

    private void checkParam(WorkOrderEvent<DaFollowInvalidEventReq, Object> event) {
        Asserts.notNull(event, "事件不能为空");
        DaFollowInvalidEventReq request = event.request();
        Asserts.notNull(request, "请求参数不能为空");
        Asserts.notNull(request.getUcPatientId(), "用户中心患者id不能为空");
        Asserts.notNull(request.getUcDoctorId(), "用户中心医生id不能为空");
        Asserts.isTrue(globalCommonEventHandler.requestOnlyCheck(request.getRequestId()), "已经在处理了");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handle(WorkOrderEvent<DaFollowInvalidEventReq, Object> event) {
        checkParam(event);
        DaFollowInvalidEventReq request = event.request();
        List<WorkorderInfo> workOrderInfoList = queryToAddFollowupDateWorkOrder(request);
        assistantCommonInvalidDeal(workOrderInfoList, WorkOrderEventType.TO_ADD_FOLLOWUP_DATE_INVALID_EVENT);
        eventRecordService.saveBatchEventRecord(createBusinessEventRecordReqList(workOrderInfoList, request.getReason()));
    }

    private List<WorkorderInfo> queryToAddFollowupDateWorkOrder(DaFollowInvalidEventReq request) {
        QueryWrapper<WorkorderInfo> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("extra_info_ucPatientId", request.getUcPatientId());
        queryWrapper.eq("extra_info_ucDoctorId", request.getUcDoctorId());
        queryWrapper.eq("business_type", WorkOrderBusinessType.TO_ADD_FOLLOWUP_DATE.getCode());
        queryWrapper.in("state", globalCommonEventHandler.getNoCompleteState());
        queryWrapper.eq("type", WorkOrderType.DA_FOLLOW.getCode());
        return workorderInfoService.list(queryWrapper);
    }


}
