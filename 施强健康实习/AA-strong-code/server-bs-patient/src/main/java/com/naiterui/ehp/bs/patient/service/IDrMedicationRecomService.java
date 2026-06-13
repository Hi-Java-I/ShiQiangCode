package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.vo.FirstIsit;

/**
 * 推荐列表
 * @author wangzehao
 */
public interface IDrMedicationRecomService {

    /**
     * 通过医生和患者ID获取该患者是不是初复诊
     * @param patientId 患者ID
     * @param doctorId 医生ID
     * @return
     */
    FirstIsit firstisit(Long patientId, Long doctorId);
}
