package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.bo.recommend.activity.ActivityTemplateBO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateRelation;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityRecordDetailInfoVO;
import com.naiterui.ehp.bs.recommend.vo.activity.ActivityReleationVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IActivityTemplateService {
    Map<Long, Integer> getActivityLabel(Set<Long> ids);

    Long getActivityTemplateId(Long prescriptionId, Integer relationType,List<Long> diagnosisIds);

    ActivityTemplateBO getActivityTemplateInfoById(Long activityTemplateId);

    List<ActivityTemplateBO> getValidActivityList(Integer activityType);

    boolean getCurrentIfExistValidActivity(Integer type);

    List<ActivityReleationVO> activityMedicationList(Long activityTemplateId);

    List<ActivityRecordDetailInfoVO> getActivityTemplateDetail(Long doctorId);

    Boolean checkActivityIsCommon(Long activityId);

    Long getActivityIdBySerialNumber(String serialNumber);

    Map<String, Integer> listActivityIdBySerialNumber(Set<String> serialNumberList);

    Boolean checkHasUnderwayActivity(Long doctorUcId);

    ActivityTemplateRelation getActivityTemplateRelation(Long activityTemplateId);

}
