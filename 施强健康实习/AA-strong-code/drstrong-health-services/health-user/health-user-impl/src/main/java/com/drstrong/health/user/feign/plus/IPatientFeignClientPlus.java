package com.drstrong.health.user.feign.plus;


import com.drstrong.health.common.dto.patient.PatientProfileBusinessDTO;
import com.drstrong.health.common.dto.patient.PatientProfileListCommonDTO;
import com.drstrong.health.common.dto.patient.PatientProfileSearchDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.feign.IPatientFeignClient;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Collections;
import java.util.List;

@Component
@Slf4j
public class IPatientFeignClientPlus {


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
        try {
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
        } catch (Exception e) {
            log.error("查询患者业务就诊人异常：{}",e);
        }
        return new PatientProfileCommonVO();
    }



    public List<Long> searchPatientProfileIds(PatientProfileSearchDTO dto) {
        try {
            log.info("搜索就诊人入参：{}",dto);
            if (dto == null) {
                return Collections.emptyList();
            }
            Result<List<Long>> result = patientFeignClient.searchPatientProfileIds(dto);
            log.info("搜索就诊人返参：{}",result);
            if (result == null || !result.isSuccess()) {
                return Collections.emptyList();
            }
            return result.getData() == null ? Collections.emptyList() : result.getData();
        } catch (Exception e) {
            log.error("搜索就诊人异常：{}",e);
            return Collections.emptyList();
        }
    }





}
