package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientAccount;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientAccountDao;

/**
 * 患者钱包账户持久化实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class PatientAccountDaoImpl extends DefaultBaseDaoImpl<PatientAccount,Long> implements IPatientAccountDao {

    @Override
    public PatientAccount getPatientAccount(Long patientId) {
        String hql = "FROM PatientAccount where patientId = ?";
        List<PatientAccount> accounts = find(hql, new Object[] { patientId });
        return accounts.size() == 0 ? null : accounts.get(0);
    }

}
