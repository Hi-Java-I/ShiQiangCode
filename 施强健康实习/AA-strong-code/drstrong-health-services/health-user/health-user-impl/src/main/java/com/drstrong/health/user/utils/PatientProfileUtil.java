package com.drstrong.health.user.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.feign.plus.IPatientFeignClientPlus;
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
    private IPatientFeignClientPlus patientFeignClientPlus;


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

    public PatientProfileCommonVO getBusinessPatientProfileInfo(Long ucPatientId, Long ucDoctorId, Integer sortType, Long patientId) {
        PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
        dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId)
                .setSortType(sortType).setPatientId(patientId);
        PatientProfileCommonVO info = patientFeignClientPlus.getBusinessPatientProfileInfo(dto);
        log.info("getBusinessPatientProfileInfo info={}", info);
        return info;
    }

    public List<Long> searchPatientProfileIds(List<Long> ucPatientIds, List<Long> ucDoctorIds, String patientProfileSearchKey) {
        PatientProfileSearchDTO dto = new PatientProfileSearchDTO();
        dto.setUcPatientIds(ucPatientIds).setUcDoctorIds(ucDoctorIds).setPatientProfileSearchKey(patientProfileSearchKey);
        log.info("searchPatientProfileIds dto={}", dto);
        if (dto == null) {
            return Collections.emptyList();
        }
        List<Long> patientProfileIds = patientFeignClientPlus.searchPatientProfileIds(dto);
        log.info("searchPatientProfileIds patientProfileIds={}", patientProfileIds);
        return patientProfileIds == null ? Collections.emptyList() : patientProfileIds;
    }



}
