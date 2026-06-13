package com.naiterui.ehp.bs.cms.modules.handle;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.enums.PatientProfileRelationTypeEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.cms.common.feign.PatientFeignClientPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PatientProfileHandler {

    @Resource
    private PatientFeignClientPlus patientFeignClientPlus;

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
