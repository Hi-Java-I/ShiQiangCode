package com.naiterui.ehp.bs.emr.service.impl;

import com.naiterui.ehp.bs.emr.remote.IDoctorFeignClient;
import com.naiterui.ehp.bs.emr.vo.doctor.RecordHospitalVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class UserInfoImpl {
    @Autowired
    private IDoctorFeignClient doctorFeignClient;


    /**
     * 根据医生id获取医生互联网医院id
     *
     * @param doctorId 医生id
     * @return {@link Integer}
     */
    public Integer getDoctorAgencyIdByDoctorId(Long doctorId){
        RecordHospitalVO recordHospitalByDoctor = doctorFeignClient.getRecordHospitalByDoctor(doctorId);
        return Optional.ofNullable(recordHospitalByDoctor)
                .map(RecordHospitalVO::getId)
                .orElseThrow(() -> new com.drstrong.health.common.exception.BusinessException("根据doctorId获取医生互联网医院信息失败"));
    }
}
