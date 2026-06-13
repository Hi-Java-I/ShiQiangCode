package com.naiterui.ehp.bs.patient.service.ai;

import com.drstrong.health.common.vo.PatientLabelBaseInfoVo;

/**
 * @author liuqiuyi
 * @date 2025/7/8 17:18
 */
public interface AiPatientLabelService {
    /**
     * 根据医生id和患者id查询患者标签基础信息
     *
     * @param ucDoctorId 医生id
     * @param ucPatientId 患者id
     * @return 患者标签基础信息
     */
    PatientLabelBaseInfoVo queryBaseInfoById(Long ucDoctorId, Long ucPatientId);
}
