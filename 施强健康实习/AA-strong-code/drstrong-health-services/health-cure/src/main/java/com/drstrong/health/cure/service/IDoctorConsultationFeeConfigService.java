package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.cure.DoctorConsultationFeeConfigRequest;
import com.drstrong.health.common.vo.cure.DoctorConsultationFeeConfigVo;
import com.drstrong.health.cure.entity.DoctorConsultationFeeConfigEntity;

/**
 * @author liuqiuyi
 * @date 2025/8/19 17:40
 */
public interface IDoctorConsultationFeeConfigService extends IService<DoctorConsultationFeeConfigEntity> {
    /**
     * 根据医生ID和患者ID获取问诊费配置
     *
     * @param ucDoctorId  医生ID
     * @param ucPatientId 患者ID
     * @return 问诊费配置
     */
    DoctorConsultationFeeConfigEntity getByDoctorAndPatient(Long ucDoctorId, Long ucPatientId);

    /**
     * 获取医生的默认问诊费配置
     *
     * @param ucDoctorId 医生ID
     * @return 默认问诊费配置
     */
    DoctorConsultationFeeConfigEntity getDefaultFeeConfig(Long ucDoctorId);

    DoctorConsultationFeeConfigVo getFeeConfig(Long ucDoctorId, Long ucPatientId);

    /**
     * 保存医生问诊费配置
     *
     * @author liuqiuyi
     * @date 2025/8/19 20:28
     */
    void saveOrUpdateFeeConfig(DoctorConsultationFeeConfigRequest doctorConsultationFeeConfigRequest);
}