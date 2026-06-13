package com.naiterui.ehp.bs.emr.handler;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.emr.mq.MqMessageHandler;
import com.naiterui.ehp.bs.emr.remote.IRecommendFeignClient;
import com.naiterui.ehp.bs.emr.remote.plus.PatientFeignClientResultPlus;
import com.naiterui.ehp.bs.emr.vo.patient.InitPatientCaseInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PatientProfileHandler {

    @Resource
    private PatientFeignClientResultPlus patientFeignClientPlus;

    @Autowired
    private IRecommendFeignClient recommendFeignClient;

    public void fillPatientProfileInfo(InitPatientCaseInfoVO infoVO, String originInstanceSn, String instanceSnDoctor) {

        // 如果有续方  先取续方的处方的就诊人
        log.info("处理就诊人信息,originInstanceSn:{},instanceSnDoctor:{}, ucPatientId={}", originInstanceSn, instanceSnDoctor, infoVO.getUcPatientId());
        Long profileId = null;
        Long ucPatientId = infoVO.getUcPatientId();
        String instanceSn = StrUtil.isNotBlank(originInstanceSn) ? originInstanceSn : (StrUtil.isNotBlank(instanceSnDoctor) ? instanceSnDoctor : null);
        if (StrUtil.isEmpty(instanceSn)) {
            // 没传时  按业务取就诊人  优先问诊中的就诊人
            Long ucDoctorId = 0L;
            if (AccountTypeEnum.isDoctor(UserUtil.getRole())) {
                ucDoctorId = UserUtil.getUserId();
            }
            PatientProfileCommonVO profileInfo = patientFeignClientPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO()
                    .setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId).setSortType(PatientProfileBusinessDTO.SORT_TYPE_ALL));

            infoVO.setPatientProfileId(profileInfo.getPatientProfileId());
            infoVO.setPatientProfileCommonVO(profileInfo);
            infoVO.setUcDoctorId(ucDoctorId);
            log.info("patientInfo 处理就诊人信息,originInstanceSn:{},instanceSnDoctor:{}, ucPatientId={},patientProfileId={}, profileInfo={}", originInstanceSn, instanceSnDoctor, ucPatientId, profileId, profileInfo);
            return;
        }

        // 优先取续方的就诊人
        profileId = recommendFeignClient.profileIdByInstanceSn(instanceSn);

        PatientProfileCommonVO vo = selectAndGetPatientProfileCommonVO(ucPatientId, profileId, null);
        infoVO.setPatientProfileId(profileId);
        infoVO.setPatientProfileCommonVO(vo);
        log.info("处理就诊人信息,originInstanceSn:{},instanceSnDoctor:{}, ucPatientId={},patientProfileId={}", originInstanceSn, instanceSnDoctor, ucPatientId, profileId);
    }

    public PatientProfileCommonVO selectAndGetPatientProfileCommonVO(Long ucPatientId, Long patientProfileId, List<Long> ucPatientIds) {
        log.info("selectAndGetPatientProfileCommonVO ucPatientId: {}, patientProfileId: {}, ucPatientIds: {}", ucPatientId, patientProfileId, ucPatientIds);
        List<PatientProfileCommonVO> patientProfileCommonVOS = listPatientProfileCommonBatch(ucPatientId, ucPatientIds);
        return getPatientProfileCommonVO(ucPatientId, patientProfileId, patientProfileCommonVOS);
    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(Long ucPatientId, List<Long> ucPatientIds) {
        if (ucPatientIds == null) {
            ucPatientIds = new ArrayList<>();
        }
        ucPatientIds.add(ucPatientId);
        ucPatientIds = ucPatientIds.stream().filter(i -> i != null && i > 0).distinct().collect(Collectors.toList());
        if (CollectionUtil.isEmpty(ucPatientIds)) {
            log.error("listPatientProfileCommonBatch ucPatientIds is empty 患者id为空");
            return Collections.emptyList();
        }

        PatientProfileListCommonDTO patientProfileListCommonDTO = new PatientProfileListCommonDTO().setUcPatientIds(ucPatientIds);
        return patientFeignClientPlus.listPatientProfileCommonBatch(patientProfileListCommonDTO);
    }

    public PatientProfileCommonVO getPatientProfileCommonVO(Long ucPatientId, Long patientProfileId, List<PatientProfileCommonVO> profileCommonVOS) {
        if (CollectionUtil.isEmpty(profileCommonVOS)) {
            return null;
        }
        PatientProfileCommonVO vo = profileCommonVOS.stream().filter(t -> t.getPatientProfileId().equals(patientProfileId)).findAny().orElse(null);
        if (vo == null) {
            vo = profileCommonVOS.stream().filter(t -> t.getUcPatientId().equals(ucPatientId))
                    .filter(t -> t.getRelation().equals(PatientProfileRelationTypeEnum.SELF.getCode())).findAny().orElse(null);
        }
        return vo;
    }

    public Long getPatientProfileId(Long ucDoctorId, Long patientId, Long ucPatientId) {
        log.info("获取就诊人信息, ucDoctorId:{}, patientId:{}, ucPatientId={}", ucDoctorId, patientId, ucPatientId);
        if ((patientId == null || patientId <= 0) && (ucPatientId == null || ucPatientId <= 0)) {
            log.warn("Invalid patientId and ucPatientId 患者id为空, 快速返回0 查询就诊人失败 ucDoctorId={}, patientId: {}, ucPatientId: {}", ucDoctorId, patientId, ucPatientId);
            return 0L;
        }

        PatientProfileCommonVO profileInfo = patientFeignClientPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO()
                .setSortType(PatientProfileBusinessDTO.SORT_TYPE_ALL).setUcDoctorId(ucDoctorId)
                .setUcPatientId(ucPatientId).setPatientId(patientId));
        if (profileInfo != null && profileInfo.getPatientProfileId() != null) {
            return profileInfo.getPatientProfileId();
        }
        return 0L;
    }

    public Long getPatientProfileIdSortDefault(Long ucDoctorId, Long patientId, Long ucPatientId) {
        log.info("获取就诊人信息, ucDoctorId:{}, patientId:{}, ucPatientId={}", ucDoctorId, patientId, ucPatientId);
        if ((patientId == null || patientId <= 0) && (ucPatientId == null || ucPatientId <= 0)) {
            log.warn("Invalid patientId and ucPatientId 患者id为空, 快速返回0 查询就诊人失败 ucDoctorId={}, patientId: {}, ucPatientId: {}", ucDoctorId, patientId, ucPatientId);
            return 0L;
        }

        PatientProfileCommonVO profileInfo = patientFeignClientPlus.getBusinessPatientProfileInfo(new PatientProfileBusinessDTO()
                .setSortType(PatientProfileBusinessDTO.SORT_TYPE_DEFAULT).setUcDoctorId(ucDoctorId)
                .setUcPatientId(ucPatientId).setPatientId(patientId));
        if (profileInfo != null && profileInfo.getPatientProfileId() != null) {
            return profileInfo.getPatientProfileId();
        }
        return 0L;
    }

    public List<Long> getSearchPatientProfileIds(String  patientProfileSearchKey, Long ucDoctorId, Long ucPatientId, Long patientId) {
        log.info("getSearchPatientProfileIds patientProfileSearchKey: {}, ucPatientId={}, ucDoctorId={}, patientId={}", patientProfileSearchKey, ucDoctorId, ucPatientId, patientId);
        if (StrUtil.isBlank(patientProfileSearchKey)) {
            return Collections.emptyList();
        }

        return patientFeignClientPlus.searchPatientProfileIds(new PatientProfileSearchDTO()
                .setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId)
                .setPatientId(patientId)
                .setPatientProfileSearchKey(patientProfileSearchKey));
    }

}
