package com.naiterui.ehp.bs.cms.common.feign;

import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class PatientFeignClientPlus {

    @Autowired
    private IPatientFeignClient patientFeignClient;


    public List<PatientProfileCommonVO> listPatientProfileInfoByUcPatientIds(@RequestBody List<Long> ucPatientIds) {
        if (ucPatientIds == null || ucPatientIds.isEmpty()) {
            return Collections.emptyList();
        }
        Result<List<PatientProfileCommonVO>> result = patientFeignClient.listPatientProfileInfoByUcPatientIds(ucPatientIds);
        if (result == null || !result.isSuccess()) {
            return Collections.emptyList();
        }
        return result.getData() == null ? Collections.emptyList() : result.getData();
    }

    public List<PatientProfileCommonVO> listPatientProfileInfo(@RequestBody List<Long> patientProfileIds) {
        if (patientProfileIds == null || patientProfileIds.isEmpty()) {
            return Collections.emptyList();
        }
        Result<List<PatientProfileCommonVO>> result = patientFeignClient.listPatientProfileInfo(patientProfileIds);
        if (result == null || !result.isSuccess()) {
            return Collections.emptyList();
        }
        return result.getData() == null ? Collections.emptyList() : result.getData();
    }

    public List<PatientProfileCommonVO> listPatientProfileCommonBatch(PatientProfileListCommonDTO dto) {
        log.info("批量查询就诊人列表公共方法入参：dto={}", dto);
        if (dto == null) {
            return Collections.emptyList();
        }
        Result<List<PatientProfileCommonVO>> result = patientFeignClient.listPatientProfileCommonBatch(dto);
        log.info("批量查询就诊人列表公共方法返参：result={}",result);
        if (result == null || !result.isSuccess()) {
            return Collections.emptyList();
        }
        return result.getData() == null ? Collections.emptyList() : result.getData();
    }


    public PatientProfileCommonVO getBusinessPatientProfileInfo(PatientProfileBusinessDTO dto){
        log.info("查询患者业务就诊人入参：{}",dto);
        if (dto == null) {
            return new PatientProfileCommonVO();
        }
        Result<PatientProfileCommonVO> info = patientFeignClient.getBusinessPatientProfileInfo(dto);
        log.info("查询患者业务就诊人返参：{}",info);
        if (info == null || !info.isSuccess()) {
            return new PatientProfileCommonVO();
        }
        return info.getData() == null ? new PatientProfileCommonVO() : info.getData();
    }

    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto) {
        log.info("查询搜索就诊人业务就诊人入参：{}", dto);
        if (dto == null) {
            return Lists.newArrayList();
        }
        Result<List<Long>> info = patientFeignClient.searchPatientProfileIds(dto);
        log.info("查询搜索就诊人业务就诊人返参：{}", info);
        if (info == null || !info.isSuccess()) {
            return Lists.newArrayList();
        }
        return info.getData() == null ? Lists.newArrayList() : info.getData();
    }

}
