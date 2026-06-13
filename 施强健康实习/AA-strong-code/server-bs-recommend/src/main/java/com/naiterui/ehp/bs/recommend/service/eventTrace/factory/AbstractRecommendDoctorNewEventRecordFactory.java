package com.naiterui.ehp.bs.recommend.service.eventTrace.factory;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.remote.IAdAssistantFeignClient;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;

@Slf4j
public class AbstractRecommendDoctorNewEventRecordFactory {

    protected List<EventUser> buildCommonEventUser(MedicationRecom recom, IAdAssistantFeignClient adAssistantFeignClient) {
        return buildCommonEventUser(recom.getDoctorId(), recom.getUcDoctorId(), recom.getUcPatientId(), adAssistantFeignClient);
    }

    protected List<EventUser> buildCommonEventUser(DrHealthPrescription healthPrescription, IAdAssistantFeignClient adAssistantFeignClient) {
        return buildCommonEventUser(healthPrescription.getDoctorId(), healthPrescription.getUcDoctorId(), healthPrescription.getUcPatientId(), adAssistantFeignClient);
    }

    protected List<EventUser> buildCommonEventUser(Long doctorId, Long ucDoctorId, Long ucPatientId, IAdAssistantFeignClient adAssistantFeignClient) {
        // 添加医生, 患者, 和BD以及其领导信息
        List<EventUser> eventUsers = new ArrayList<>();
        EventUser doctorEventUser = new EventUser().setUserId(ucDoctorId).setUserType(AccountTypeEnum.DOCTOR.getValue());
        EventUser patientEventUser = new EventUser().setUserId(ucPatientId).setUserType(AccountTypeEnum.PATIENT.getValue());
        eventUsers.add(doctorEventUser);
        eventUsers.add(patientEventUser);

        Result<List<EventUser>> result = adAssistantFeignClient.getAllBdAndLeaderInfoByDoctorInfo(doctorId);
        if (result == null || CollectionUtil.isEmpty(result.getData())) {
            log.error("获取BD及其组织架构失败,doctorId={}, result:{}", doctorId, JSONObject.toJSONString(result));
            return eventUsers;
        }
        eventUsers.addAll(result.getData());
        return eventUsers;
    }
}
