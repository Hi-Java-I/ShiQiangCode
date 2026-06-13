package com.naiterui.ehp.bs.doctor.utils;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.doctor.fegin.plus.PatientFeignClientPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class PatientProfileUtil {


    @Autowired
    private PatientFeignClientPlus patientFeignClientPlus;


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
        return patientFeignClientPlus.listPatientProfileCommonBatchResponseVO(patientProfileListCommonDTO);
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
        PatientProfileCommonVO info = patientFeignClientPlus.getBusinessPatientProfileInfoResponseVO(dto);
        log.info("getBusinessPatientProfileInfo info={}", info);
        return info;
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfoSortDefault(Long ucPatientId, Long ucDoctorId, Long patientId) {
        PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
        dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId)
                .setSortType(PatientProfileBusinessDTO.SORT_TYPE_DEFAULT).setPatientId(patientId);
        PatientProfileCommonVO info = patientFeignClientPlus.getBusinessPatientProfileInfoResponseVO(dto);
        log.info("getBusinessPatientProfileInfo info={}", info);
        return info;
    }


    public List<Long> searchPatientProfileIdsResponseVO(String patientProfileSearchKey,Long ucPatientId, List<Long> ucPatientIds, Long ucDoctorId, List<Long> ucDoctorIds) {
        PatientProfileSearchDTO dto = new PatientProfileSearchDTO();
        dto.setUcPatientId(ucPatientId).setPatientProfileSearchKey(patientProfileSearchKey)
                .setUcDoctorId(ucDoctorId).setUcDoctorIds(ucDoctorIds)
                .setUcPatientIds(ucPatientIds);
        return patientFeignClientPlus.searchPatientProfileIdsResponseVO(dto);
    }



}
