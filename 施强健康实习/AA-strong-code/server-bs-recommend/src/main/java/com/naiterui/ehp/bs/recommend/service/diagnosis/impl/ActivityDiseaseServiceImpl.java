package com.naiterui.ehp.bs.recommend.service.diagnosis.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.vo.BsUserInfoVO;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.domain.activity.ActivityDisease;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplate;
import com.naiterui.ehp.bp.domain.activity.request.PatientAutoEnterGroupReq;
import com.naiterui.ehp.bp.domain.activity.request.UploadActivityDiseaseReq;
import com.naiterui.ehp.bs.recommend.mapper.ActivityDiseaseMapper;
import com.naiterui.ehp.bs.recommend.mapper.ActivityTemplateMapper;
import com.naiterui.ehp.bs.recommend.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.recommend.remote.plus.UcUserFacadePlus;
import com.naiterui.ehp.bs.recommend.service.diagnosis.ActivityDiseaseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.drstrong.health.common.vo.prescription.ActivityDiseaseVO;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author huangpeng
 * @description ActivityDiseaseServiceImpl
 * @since 2024/8/7
 */
@Service
@Slf4j
public class ActivityDiseaseServiceImpl implements ActivityDiseaseService {

    @Resource
    private ActivityDiseaseMapper activityDiseaseMapper;

    @Resource
    private ActivityTemplateMapper activityTemplateMapper;

    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private UcUserFacadePlus ucUserFacadePlus;

    /**
     * 上传临观病例
     *
     * @param uploadActivityDiseaseReq
     */
    @Override
    public void upload(UploadActivityDiseaseReq uploadActivityDiseaseReq) {
        Ensure.that(StrUtil.isEmpty(uploadActivityDiseaseReq.getPatientName())).isFalse().orThrowBusinessException("患者姓名不能为空");
        Ensure.that(Objects.isNull(uploadActivityDiseaseReq.getPatientAge())).isFalse().orThrowBusinessException("患者年龄不能为空");
        Ensure.that(Objects.isNull(uploadActivityDiseaseReq.getPatientGender())).isFalse().orThrowBusinessException("患者性别不能为空");
        Ensure.that(CollectionUtil.isEmpty(uploadActivityDiseaseReq.getDiagnosisInfo())).isFalse().orThrowBusinessException("诊断不能为空");
        Ensure.that(Objects.isNull(uploadActivityDiseaseReq.getMedicineCycle())).isFalse().orThrowBusinessException("用药周期不能为空");
        Ensure.that(Objects.isNull(uploadActivityDiseaseReq.getMedicineBeginTime())).isFalse().orThrowBusinessException("用药开始时间不能为空");
        Long userId = UserUtil.getUserId();
        ActivityDisease activityDisease = new ActivityDisease();
        activityDisease.setPatientUcId(uploadActivityDiseaseReq.getPatientUcId());
        activityDisease.setPatientName(uploadActivityDiseaseReq.getPatientName());
        activityDisease.setPatientAge(uploadActivityDiseaseReq.getPatientAge());
        activityDisease.setPatientGender(uploadActivityDiseaseReq.getPatientGender());
        activityDisease.setActivityTemplateId(uploadActivityDiseaseReq.getActivityTemplateId());
        activityDisease.setDiagnosisInfo(JSON.toJSONString(uploadActivityDiseaseReq.getDiagnosisInfo().stream().map(UploadActivityDiseaseReq.diagnosisInfoVO::getName).collect(Collectors.toList())));
        activityDisease.setMedicineName(uploadActivityDiseaseReq.getMedicineName());
        activityDisease.setMedicineCycle(uploadActivityDiseaseReq.getMedicineCycle());
        activityDisease.setMedicineBeginTime(uploadActivityDiseaseReq.getMedicineBeginTime());
        activityDisease.setIllnessDescription(uploadActivityDiseaseReq.getIllnessDescription());
        activityDisease.setCaseImageInfo(JSON.toJSONString(uploadActivityDiseaseReq.getCaseImageInfo()));
        activityDisease.setCheckListImageInfo(JSON.toJSONString(uploadActivityDiseaseReq.getCheckListImageInfo()));
        LocalDateTime now = LocalDateTime.now();
        activityDisease.setUploaderType(UserUtil.getRole());
        activityDisease.setUploaderUcId(userId);
        activityDisease.setCreatedAt(now);
        activityDisease.setCreatedBy(userId);
        activityDisease.setChangedAt(now);
        activityDisease.setChangedBy(userId);
        activityDiseaseMapper.insert(activityDisease);
        //自动入组
        PatientAutoEnterGroupReq patientAutoEnterGroupReq = new PatientAutoEnterGroupReq();
        patientAutoEnterGroupReq.setActivityTemplateId(uploadActivityDiseaseReq.getActivityTemplateId());
        patientAutoEnterGroupReq.setUcPatientId(uploadActivityDiseaseReq.getPatientUcId());
        if (AccountTypeEnum.ASSISTANT.getValue().equals(UserUtil.getRole())) {
            patientAutoEnterGroupReq.setUcDoctorId(uploadActivityDiseaseReq.getDoctorUcId());
        } else {
            patientAutoEnterGroupReq.setUcDoctorId(userId);
        }
        patientAutoEnterGroupReq.setUserId(userId);
        doctorFeignClient.patientAutoEnterGroup(patientAutoEnterGroupReq);
    }

    @Override
    public PageResult<ActivityDiseaseVO> getActivityDiseasePage(Long patientUcId, Integer pageNo, Integer pageSize) {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<Long> pageParam = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, pageSize);
        IPage<ActivityDiseaseVO> page = activityDiseaseMapper.getActivityDiseasePage(pageParam, patientUcId);
        if (CollectionUtil.isNotEmpty(page.getRecords())) {
            Set<Long> doctorIds = page.getRecords().stream().filter(s -> AccountTypeEnum.DOCTOR.getValue().equals(s.getUploaderType())).map(s -> Long.valueOf(s.getUploaderUcId())).collect(Collectors.toSet());
            List<Long> bdIds = page.getRecords().stream().filter(s -> AccountTypeEnum.ASSISTANT.getValue().equals(s.getUploaderType())).map(s -> Long.valueOf(s.getUploaderUcId())).collect(Collectors.toList());
            Map<Long, DoctorCityInfo> doctorCityInfoMap = Maps.newHashMap();
            if (CollectionUtil.isNotEmpty(doctorIds)) {
                List<DoctorCityInfo> listResponseVO = doctorFeignClient.listDoctorCityInfoById(doctorIds);
                doctorCityInfoMap.putAll(listResponseVO.stream().collect(Collectors.toMap(DoctorCityInfo::getUcDoctorId, dto -> dto, (v1, v2) -> v1)));
            }
            Map<Long, BsUserInfoVO> bdnfoMap = Maps.newHashMap();
            if (CollectionUtil.isNotEmpty(bdIds)) {
                List<BsUserInfoVO> bsUserInfoVOS = ucUserFacadePlus.selectByUcUserIds(bdIds);
                bdnfoMap.putAll(bsUserInfoVOS.stream().collect(Collectors.toMap(BsUserInfoVO::getUcUserId, dto -> dto, (v1, v2) -> v1)));
            }
            Map<Long, ActivityTemplate> activityTemplateMap = activityTemplateMapper.selectList(new LambdaQueryWrapper<ActivityTemplate>()
                            .in(ActivityTemplate::getId, page.getRecords().stream().map(ActivityDiseaseVO::getActivityTemplateId).collect(Collectors.toSet()))
                            .eq(ActivityTemplate::getDeleteFlag, DelFlagEnum.NO.getValue()))
                    .stream().collect(Collectors.toMap(ActivityTemplate::getId, dto -> dto, (v1, v2) -> v1));
            for (ActivityDiseaseVO record : page.getRecords()) {
                record.setDiagnosisInfoVOList(record.getDiagnosisList().stream().map(s -> {
                    ActivityDiseaseVO.diagnosisInfoVO vo = new ActivityDiseaseVO.diagnosisInfoVO();
                    vo.setName(s);
                    return vo;
                }).collect(Collectors.toList()));
                record.setUploader(AccountTypeEnum.DOCTOR.getValue().equals(record.getUploaderType()) ? AccountTypeEnum.DOCTOR.getDescription() + "-" + doctorCityInfoMap.get(record.getUploaderUcId()).getDoctorName() :
                        AccountTypeEnum.ASSISTANT.getDescription() + "-" + bdnfoMap.get(record.getUploaderUcId()).getUserName());
                record.setMedicineEndTime(record.getMedicineBeginTime().plusDays(record.getMedicineCycle()));
                record.setActivityTemplateName(Objects.nonNull(activityTemplateMap.get(record.getActivityTemplateId())) ? activityTemplateMap.get(record.getActivityTemplateId()).getActivityTemplateName() : CharSequenceUtil.EMPTY);
            }
        }
        return new PageResult<>(page.getRecords(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }
}
