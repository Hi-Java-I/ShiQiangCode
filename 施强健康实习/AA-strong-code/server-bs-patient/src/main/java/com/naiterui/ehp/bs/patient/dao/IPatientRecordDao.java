package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.PatientRecord;

/**
 * 患者诊疗记录持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IPatientRecordDao {

    /**
     * 更新诊疗记录
     * IPatientRecordDao.saveOrUpdate()
     * @Author Amber
     * @Date 2016年6月28日
     * @since 1.0.0
     * @param record
     */
    void saveOrUpdate(PatientRecord record);

    /**
     * 获取指定手机联系人诊疗记录列表
     * IPatientRecordDao.getContactRecords()
     * @Author Amber
     * @Date 2016年6月28日
     * @since 1.0.0
     * @param contactIds
     * @return
     */
    List<PatientRecord> getContactRecords(List<Long> contactIds);

}
