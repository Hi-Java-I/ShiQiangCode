package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.PatientAccountHistory;
import com.naiterui.common.repository.page.Page;

/**
 * 患者钱包账户历史就持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IPatientAccountHistoryDao {
    /**
     * 获取患者钱包账户流水记录
     * IPatientAccountHistoryDao.getPatientAccountHistory()
     * @Author Amber
     * @Date 2016年1月14日
     * @since 1.0.0
     * @param patientId
     * @param page TODO
     * @param num TODO
     * @return
     */
    Page<PatientAccountHistory> getPatientAccountHistory(Long patientId, int page, int num);

}
