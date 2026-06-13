package com.naiterui.ehp.bs.cms.modules.activity.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.dto.prescription.CommonDiagnosisDTO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.product.model.enums.DelFlagEnum;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateDiagnosis;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.activity.service.ActivityTemplateDiagnosisService;
import com.naiterui.ehp.bs.cms.modules.recommend.mapper.ActivityTemplateDiagnosisMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description ActivityTemplateDiagnosisServiceImpl
 * @since 2024/8/5
 */
@DS(DsName.EHP)
@Service
@Slf4j
public class ActivityTemplateDiagnosisServiceImpl extends ServiceImpl<ActivityTemplateDiagnosisMapper, ActivityTemplateDiagnosis> implements ActivityTemplateDiagnosisService {

    /**
     * 批量保存临观活动诊断信息
     *
     * @param diagnosisList
     * @param activityTemplate
     */
    @Override
    public void saveDiagnosisList(List<CommonDiagnosisDTO> diagnosisList, ActivityTemplate activityTemplate) {
        if (CollectionUtils.isEmpty(diagnosisList)) {
            return;
        }
        List<ActivityTemplateDiagnosis> activityTemplateDiagnosisList = Lists.newArrayList();
        for (CommonDiagnosisDTO commonDiagnosisDTO : diagnosisList) {
            ActivityTemplateDiagnosis activityTemplateDiagnosis = new ActivityTemplateDiagnosis();
            activityTemplateDiagnosis.setActivityTemplateId(activityTemplate.getId());
            activityTemplateDiagnosis.setDiagnosisType(commonDiagnosisDTO.getDiagnosisType());
            activityTemplateDiagnosis.setDiagnosisId(commonDiagnosisDTO.getDiagnosisId());
            activityTemplateDiagnosis.setDiagnosisName(commonDiagnosisDTO.getDiagnosisName());
            LocalDateTime now = LocalDateTime.now();
            activityTemplateDiagnosis.setCreatedAt(now);
            activityTemplateDiagnosis.setCreatedBy(UserUtil.getUserId());
            activityTemplateDiagnosis.setChangedAt(now);
            activityTemplateDiagnosis.setChangedBy(UserUtil.getUserId());
            activityTemplateDiagnosisList.add(activityTemplateDiagnosis);
        }
        this.saveBatch(activityTemplateDiagnosisList);
    }

    @Override
    public List<CommonDiagnosisDTO> getDiagnosisListByTemplateId(Long activityTemplateId) {
        LambdaQueryWrapper<ActivityTemplateDiagnosis> lambdaQueryWrapper = new LambdaQueryWrapper<ActivityTemplateDiagnosis>()
                .eq(ActivityTemplateDiagnosis::getActivityTemplateId, activityTemplateId)
                .eq(ActivityTemplateDiagnosis::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        List<ActivityTemplateDiagnosis> activityTemplateDiagnosisList = baseMapper.selectList(lambdaQueryWrapper);
        if (CollectionUtils.isEmpty(activityTemplateDiagnosisList)) {
            return Lists.newArrayList();
        }
        return activityTemplateDiagnosisList.stream().map(s -> {
            CommonDiagnosisDTO commonDiagnosisDTO = new CommonDiagnosisDTO();
            commonDiagnosisDTO.setDiagnosisId(s.getDiagnosisId());
            commonDiagnosisDTO.setDiagnosisType(s.getDiagnosisType());
            commonDiagnosisDTO.setDiagnosisName(s.getDiagnosisName());
            return commonDiagnosisDTO;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ActivityTemplateDiagnosis> getDiagnosisListByTemplateIdList(List<Long> templateIdList) {
        if (CollectionUtils.isEmpty(templateIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ActivityTemplateDiagnosis> lambdaQueryWrapper = new LambdaQueryWrapper<ActivityTemplateDiagnosis>()
                .in(ActivityTemplateDiagnosis::getActivityTemplateId, templateIdList)
                .eq(ActivityTemplateDiagnosis::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    public List<Long> checkactivityTemplateDiagnosis(Long activityTemplateId, List<Long> diagnosisList) {
        if (CollectionUtils.isEmpty(diagnosisList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ActivityTemplateDiagnosis> lambdaQueryWrapper = new LambdaQueryWrapper<ActivityTemplateDiagnosis>()
                .in(ActivityTemplateDiagnosis::getDiagnosisId, diagnosisList)
                .eq(ActivityTemplateDiagnosis::getDelFlag, DelFlagEnum.UN_DELETED.getCode())
                .ne(Objects.nonNull(activityTemplateId), ActivityTemplateDiagnosis::getActivityTemplateId, activityTemplateId);
        List<ActivityTemplateDiagnosis> activityTemplateDiagnosisList = baseMapper.selectList(lambdaQueryWrapper);
        return activityTemplateDiagnosisList.stream().map(ActivityTemplateDiagnosis::getActivityTemplateId).distinct().collect(Collectors.toList());
    }
}
