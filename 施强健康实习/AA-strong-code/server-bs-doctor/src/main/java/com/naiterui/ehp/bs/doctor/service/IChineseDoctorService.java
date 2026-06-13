package com.naiterui.ehp.bs.doctor.service;

import java.util.Map;
import java.util.Set;

/**
 * 中医service
 */
public interface IChineseDoctorService {

    /**
     * 是否中医
     * @param doctorId
     * @return
     */
    Boolean ifChinese(Long doctorId);

    /**
     * 医生姓名批量查询
     * @param doctorIds
     * @return
     */
    Map<Long,String> doctorNames(Set<Long> doctorIds);
}
