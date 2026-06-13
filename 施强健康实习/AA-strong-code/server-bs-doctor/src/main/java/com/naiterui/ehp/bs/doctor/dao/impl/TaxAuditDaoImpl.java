package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.TaxCertificationAudit;
import com.naiterui.ehp.bs.doctor.dao.ITaxAuditDao;

import org.springframework.stereotype.Repository;

@Repository
public class TaxAuditDaoImpl extends DefaultBaseDaoImpl<TaxCertificationAudit, Long> implements ITaxAuditDao {

    @Override
    public TaxCertificationAudit getTaxAudit(Long doctorId) {
        return super.findOne("FROM TaxCertificationAudit WHERE doctorId=? ", doctorId);
    }
}
