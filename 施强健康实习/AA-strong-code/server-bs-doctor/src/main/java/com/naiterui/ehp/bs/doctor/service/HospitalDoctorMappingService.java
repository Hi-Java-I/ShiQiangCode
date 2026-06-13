package com.naiterui.ehp.bs.doctor.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.HospitalDoctorMapping;
import com.naiterui.ehp.bs.doctor.request.HospitalMappingRequest;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/9 9:54
 */
public interface HospitalDoctorMappingService extends IService<HospitalDoctorMapping> {
    /**
     * 同步医院医生映射
     */
    void syncDoctorsWithHospital();

    /**
     * 根据医生ID或者ucDoctorId查医院医生ID
     *
     * @param ucDoctorId
     * @param doctorId
     * @return
     */
    String queryHospitalDoctorId(Long ucDoctorId, Long doctorId);

    /**
     * 根据医生ID或者ucDoctorId查医院医生ID
     *
     * @param ucDoctorId
     * @param doctorId
     * @param hospitalId
     * @return
     */
    String queryHospitalDoctorIdByHospitalId(Long ucDoctorId, Long doctorId, Long hospitalId);

    /**
     * 根据条件查询医院映射关系
     * @param hospitalMappingRequest
     * @return
     */
    List<HospitalDoctorMapping> queryHospitalMapping (HospitalMappingRequest hospitalMappingRequest);

}
