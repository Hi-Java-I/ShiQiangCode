package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.PatientAccount;

/**
 * 患者钱包账户持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IPatientAccountDao {
    /**
     * 获取患者钱包账户
     * IPatientAccountDao.getPatientAccount()
     * @Author Amber
     * @Date 2016年1月14日
     * @since 1.0.0
     * @param patientId
     * @return
     */
    PatientAccount getPatientAccount(Long patientId);

}
