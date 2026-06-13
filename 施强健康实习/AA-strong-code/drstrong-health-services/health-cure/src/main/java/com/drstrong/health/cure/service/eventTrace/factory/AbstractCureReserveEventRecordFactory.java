package com.drstrong.health.cure.service.eventTrace.factory;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.constant.EventTraceConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.model.trace.cure.CureReserveActionRecordInfo;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.cure.entity.servicepack.CureReserveOrder;
import com.drstrong.health.cure.feign.IAdAssistantFeignClient;
import com.drstrong.health.eventtrace.enums.EventCategoryEnum;
import com.drstrong.health.eventtrace.model.event.content.CureReserveEventContent;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import lombok.extern.slf4j.Slf4j;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Slf4j
public class AbstractCureReserveEventRecordFactory {

    protected List<EventUser> buildCommonEventUser(CureReserveOrder finalCureReserve, Integer role, IAdAssistantFeignClient adAssistantFeignClient) {
        // 添加医生, 患者, 和BD以及其领导信息
        List<EventUser> eventUsers = new ArrayList<>();
        EventUser doctorEventUser = new EventUser().setUserId(finalCureReserve.getUcDoctorId()).setUserType(AccountTypeEnum.DOCTOR.getValue());
        EventUser patientEventUser = new EventUser().setUserId(finalCureReserve.getUcPatientId()).setUserType(AccountTypeEnum.PATIENT.getValue());
        eventUsers.add(doctorEventUser);
        eventUsers.add(patientEventUser);

        Result<List<EventUser>> result = adAssistantFeignClient.getAllBdAndLeaderInfoByDoctorInfo(finalCureReserve.getDoctorId());
        if (result == null || CollectionUtil.isEmpty(result.getData())) {
            log.info("获取BD及其组织架构失败,doctorId={}, result:{}", finalCureReserve.getDoctorId(), JSONObject.toJSONString(result));
            return eventUsers;
        }
        eventUsers.addAll(result.getData());
        return eventUsers;
    }

    protected CureReserveEventContent buildCureReserveEventContent(CureReserveOrder beforeCureReserve, CureReserveOrder finalCureReserve, Integer role, IAdAssistantFeignClient adAssistantFeignClient) {
        CureReserveEventContent eventContent = new CureReserveEventContent();
        CureReserveEventContent.CureReserveInfo beforeModifyInfo = BeanMapper.map(beforeCureReserve, CureReserveEventContent.CureReserveInfo.class);
        CureReserveEventContent.CureReserveInfo afterModifyInfo = BeanMapper.map(finalCureReserve, CureReserveEventContent.CureReserveInfo.class);
        eventContent.setBeforeModifyInfo(beforeModifyInfo);
        eventContent.setAfterModifyInfo(afterModifyInfo);
        List<EventUser> eventUsers = buildCommonEventUser(finalCureReserve, role, adAssistantFeignClient);
        eventContent.setEventUser(JSONArray.toJSONString(eventUsers));
        return eventContent;

    }

    protected BusinessEventRecordAddRequest buildBaseEventRequest(CureReserveEventContent eventContent, Integer role) {
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.CURE_RESERVE.getCategory())
                .setBusinessType(EventTraceConstant.BUSINESS_TYPE_CURE_RESERVE)
                .setBusinessId(eventContent.getAfterModifyInfo().getId().toString())
                .setCorrelationId(eventContent.getAfterModifyInfo().getReserveSn())
                .setEventUser(eventContent.getAfterModifyInfo().getUpdateBy())
                .setEventContent(JSON.toJSONString(eventContent))
                .setEventUserType(role)
                .setEventTime(LocalDateTimeUtil.now())
                .setRemarks(eventContent.getAfterModifyInfo().getRemark());
        return request;
    }

    protected BusinessEventRecordAddRequest buildBaseActionRecordEventRequest(CureReserveActionRecordInfo eventContent) {
        BusinessEventRecordAddRequest request = new BusinessEventRecordAddRequest();
        request.setEventCategory(EventCategoryEnum.CURE_RESERVE.getCategory())
                .setBusinessType(EventTraceConstant.BUSINESS_TYPE_CURE_RESERVE)
                .setBusinessId(eventContent.getCureReserveId().toString())
                .setEventUser(eventContent.getCureReserveInfo().getCreatedBy())
                .setEventContent(JSON.toJSONString(eventContent))
                .setEventTime(eventContent.getCureReserveInfo().getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                // 设置为提交的角色
                .setEventUserType(eventContent.getSubmitRoleAccountType())
                // 该字段设置为复诊预约入口 1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约
                .setCorrelationId(eventContent.getReserveEntry().toString())
                // 设置remark为是否修改复诊日期
                .setRemarks(eventContent.getModifyReserveDateFlag().toString());
        return request;
    }
}
