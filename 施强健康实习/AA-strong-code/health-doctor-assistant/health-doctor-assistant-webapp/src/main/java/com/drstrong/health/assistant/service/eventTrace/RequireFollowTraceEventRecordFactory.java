package com.drstrong.health.assistant.service.eventtrace;

import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.letao.work.order.model.response.workorder.WorkOrderInfoResp;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.assistant.feign.pro.WorkOrderCenterFeignPlus;
import com.drstrong.health.assistant.model.request.RequireFollowTraceEventReq;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.eventtrace.enums.BaseEvent;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.WorkOrderEventContent;
import com.drstrong.health.eventtrace.model.event.factory.BusinessEventRecordFactory;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * @ClassName RequireFollowTraceEventRecordFactory
 * @Description
 * @Author xuchenkang
 * @Date 2024/12/12 11:58
 */
public class RequireFollowTraceEventRecordFactory implements BusinessEventRecordFactory {
    private RequireFollowTraceEventReq requireFollowTraceEventReq;
    private WorkOrderInfoResp workOrderInfoResp;

    public RequireFollowTraceEventRecordFactory(RequireFollowTraceEventReq requireFollowTraceEventReq, WorkOrderInfoResp workOrderInfoResp) {
        this.requireFollowTraceEventReq = requireFollowTraceEventReq;
        this.workOrderInfoResp = workOrderInfoResp;

    }

    @Override
    public List<BusinessEventRecordAddRequest> buildEventRecord(BaseEvent baseEvent) {
        List<BusinessEventRecordAddRequest> businessEventRecordAddRequestList = Lists.newArrayList();
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setBusinessId(requireFollowTraceEventReq.getBussinessId())
                .setEventCategory(EventCategoryEnum.PATIENT_GUIDE.getCategory())
                .setBusinessType(requireFollowTraceEventReq.getBussinessType())
                .setEventType(requireFollowTraceEventReq.getBussinessType())
                .setEventContent(JSON.toJSONString(workOrderInfoResp))
                .setEventReason(EventTraceConstant.REQUIRE_FOLLOW_TRACE_REASON)
                .setEventUser(requireFollowTraceEventReq.getPatientVO().getUcUserId())
                .setEventUserType(AccountTypeEnum.PATIENT.getValue())
                .setEventTime(LocalDateTimeUtil.now())
                .setRemarks(StrUtil.EMPTY);
        businessEventRecordAddRequestList.add(request);
        return businessEventRecordAddRequestList;
    }
}
