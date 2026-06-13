package com.drstrong.health.cure.util;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.plus.PatientFeignPlus;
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
    private PatientFeignPlus patientFeignClientPlus;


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
        try {
            PatientProfileBusinessDTO dto = new PatientProfileBusinessDTO();
            dto.setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId)
                    .setSortType(sortType).setPatientId(patientId);
            log.info("查询患者业务就诊人入参：{}", JSON.toJSONString(dto));
            PatientProfileCommonVO info = patientFeignClientPlus.getBusinessPatientProfileInfo(dto);
            log.info("getBusinessPatientProfileInfo info={}", info);
            return info;
        } catch (Exception e) {
            log.error("查询患者业务就诊人异常", e);
        }
        return new PatientProfileCommonVO();
    }


    public List<Long> searchPatientProfileIds(Long ucPatientId, Long ucDoctorId, String patientProfileSearchKey) {
        PatientProfileSearchDTO request = new PatientProfileSearchDTO();
        request.setPatientProfileSearchKey(patientProfileSearchKey).setUcPatientId(ucPatientId).setUcDoctorId(ucDoctorId);
        return patientFeignClientPlus.searchPatientProfileIds(request);
    }


    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        return patientFeignClientPlus.listPatientProfileInfo(patientProfileIds);
    }
}
