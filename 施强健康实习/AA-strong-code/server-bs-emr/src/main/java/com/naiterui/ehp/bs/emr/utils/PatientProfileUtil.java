package com.naiterui.ehp.bs.emr.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.emr.remote.plus.PatientFeignClientResultPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author qzy
 */
@Slf4j
@Component
public class PatientProfileUtil {


    @Autowired
    private PatientFeignClientResultPlus patientFeignClientResultPlus;


    public List<Long> searchPatientProfileIdsResponseVO(Long ucDoctorId, String patientProfileSearchKey, Long ucPatientId) {
        PatientProfileSearchDTO dto = new PatientProfileSearchDTO();
        dto.setUcDoctorId(ucDoctorId).setUcPatientId(ucPatientId).setPatientProfileSearchKey(patientProfileSearchKey);
        log.info("searchPatientProfileIdsResponseVO入参信息dto：{}", dto);
        List<Long> ids = patientFeignClientResultPlus.searchPatientProfileIds(dto);
        log.info("searchPatientProfileIdsResponseVO出参信息ids：{}", ids);
        return ids;
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfo(Long ucPatientId, Long ucDoctorId, Integer sortType) {
        PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
        dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId).setSortType(sortType);
        log.info("getBusinessPatientProfileInfo入参信息dto：{}", dto);
        PatientProfileCommonVO vo = patientFeignClientResultPlus.getBusinessPatientProfileInfo(dto);
        log.info("getBusinessPatientProfileInfo出参信息vo：{}", vo);
        return vo;
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfoSortDefault(Long ucPatientId, Long ucDoctorId) {
        PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
        dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId).setSortType(PatientProfileBusinessDTO.SORT_TYPE_DEFAULT);
        log.info("getBusinessPatientProfileInfo入参信息dto：{}", dto);
        PatientProfileCommonVO vo = patientFeignClientResultPlus.getBusinessPatientProfileInfo(dto);
        log.info("getBusinessPatientProfileInfo出参信息vo：{}", vo);
        return vo;
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfoSortAll(Long ucPatientId, Long ucDoctorId) {
        PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
        dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId).setSortType(PatientProfileBusinessDTO.SORT_TYPE_ALL);
        log.info("getBusinessPatientProfileInfo入参信息dto：{}", dto);
        PatientProfileCommonVO vo = patientFeignClientResultPlus.getBusinessPatientProfileInfo(dto);
        log.info("getBusinessPatientProfileInfo出参信息vo：{}", vo);
        return vo;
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
        return patientFeignClientResultPlus.listPatientProfileCommonBatch(patientProfileListCommonDTO);
    }


    public PatientProfileCommonVO getPatientProfileById(Long patientProfileId) {
        if (patientProfileId == null || patientProfileId <= 0) {
            return null;
        }
        PatientProfileListCommonDTO patientProfileListCommonDTO = new PatientProfileListCommonDTO().setPatientProfileIds(Collections.singletonList(patientProfileId));
        List<PatientProfileCommonVO> patientProfileCommonVOS = patientFeignClientResultPlus.listPatientProfileCommonBatch(patientProfileListCommonDTO);
        return CollectionUtil.isNotEmpty(patientProfileCommonVOS) ? patientProfileCommonVOS.get(0) : null;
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



}
