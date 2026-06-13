package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.TaxCertificationAudit;

public interface ITaxAuditDao extends IEntityDao<TaxCertificationAudit, Long> {

    /**
     * 获取审核信息
     * @param doctorId 医生ID
     * @return info
     */
    TaxCertificationAudit getTaxAudit(Long doctorId);
}
