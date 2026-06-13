package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientAccountHistory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.patient.dao.IPatientAccountHistoryDao;

/**
 * 患者钱包账户历史就持久化接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class PatientAccountHistoryDaoImpl extends DefaultBaseDaoImpl<PatientAccountHistory,Long> implements IPatientAccountHistoryDao {

    @Override
    public Page<PatientAccountHistory> getPatientAccountHistory(Long patientId, int page, int num) {
        String hql = "FROM PatientAccountHistory where patientId=?";
        Page<PatientAccountHistory> historyPage = pagedQuery(hql, page, num, patientId);
        return historyPage;
    }

}
