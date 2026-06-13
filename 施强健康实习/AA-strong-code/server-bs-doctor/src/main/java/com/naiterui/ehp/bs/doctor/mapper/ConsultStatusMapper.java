package com.naiterui.ehp.bs.doctor.mapper;

import java.util.List;

/**
 * @author zxr
 */
public interface ConsultStatusMapper {

    /**
     * 获取医生问诊量
     * @param doctorIds
     * @param rule
     * @return
     */
    List<Long> getDoctorNumberOfConsultations(List<Long> doctorIds, String rule);

}
