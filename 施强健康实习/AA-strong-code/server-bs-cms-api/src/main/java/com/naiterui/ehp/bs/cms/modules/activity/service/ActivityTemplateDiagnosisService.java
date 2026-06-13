package com.naiterui.ehp.bs.cms.modules.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateDiagnosis;

import java.util.List;

/**
 * @author huangpeng
 * @description ActivityDiagnosisService
 * @since 2024/8/5
 */

public interface ActivityTemplateDiagnosisService extends IService<ActivityTemplateDiagnosis> {

    void saveDiagnosisList(List<CommonDiagnosisDTO> diagnosisList, ActivityTemplate activityTemplate);

    List<CommonDiagnosisDTO> getDiagnosisListByTemplateId(Long activityTemplateId);

    List<ActivityTemplateDiagnosis> getDiagnosisListByTemplateIdList(List<Long> collect);

    List<Long> checkactivityTemplateDiagnosis(Long activityTemplateId, List<Long> diagnosisList);
}
