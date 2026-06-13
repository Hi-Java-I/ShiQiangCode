package com.naiterui.ehp.bs.doctor.fegin.plus;

import cn.strong.common.utils.CollectionUtils;
import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
@Slf4j
public class PatientFeignClientPlus {

    @Autowired
    private PatientFeignClient patientFeignClient;

    public List<PatientProfileCommonVO> listPatientProfileInfo(List<Long> patientProfileIds) {
        if (CollectionUtils.isEmpty(patientProfileIds)) {
            return Collections.emptyList();
        }
        List<PatientProfileCommonVO> result = patientFeignClient.listPatientProfileInfoResponseVO(patientProfileIds);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result;
    }

    public List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(List<Long> ucPatientIds) {
        if (CollectionUtils.isEmpty(ucPatientIds)) {
            return Collections.emptyList();
        }
        List<PatientProfileCommonVO> result = patientFeignClient.listPatientProfileInfoByUcPatientIdsResponseVO(ucPatientIds);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result;
    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatchResponseVO(PatientProfileListCommonDTO dto) {
        if (dto == null) {
            return Collections.emptyList();
        }
        List<PatientProfileCommonVO> result = patientFeignClient.listPatientProfileCommonBatchResponseVO(dto);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result;
    }

    public PatientProfileCommonVO getBusinessPatientProfileInfoResponseVO(PatientProfileBusinessDTO dto) {
        log.info("得到当前业务就诊人 dto={}", dto);
        if (dto == null) {
            return new PatientProfileCommonVO();
        }
        PatientProfileCommonVO result = patientFeignClient.getBusinessPatientProfileInfoResponseVO(dto);
        log.info("得到当前业务就诊人 result={}", result);
        if (result == null){
            return new PatientProfileCommonVO();
        }
        return result;
    }

    public List<Long> searchPatientProfileIdsResponseVO(PatientProfileSearchDTO dto) {
        log.info("搜索就诊人 dto={}", dto);
        if (dto == null) {
            return Collections.emptyList();
        }
        List<Long> result = patientFeignClient.searchPatientProfileIdsResponseVO(dto);
        log.info("搜索就诊人 result={}", result);
        if (CollectionUtils.isEmpty(result)) {
            return Collections.emptyList();
        }
        return result;
    }

}
