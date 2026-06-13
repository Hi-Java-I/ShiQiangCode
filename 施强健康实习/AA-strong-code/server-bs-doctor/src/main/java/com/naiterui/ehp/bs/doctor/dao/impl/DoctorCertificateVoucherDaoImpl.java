/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorCertificateVoucher;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDoctorCertificateVoucherDao;

/**
 * @author Ldl 
 * @since 1.0.0
 */
@Repository
public class DoctorCertificateVoucherDaoImpl extends DefaultBaseDaoImpl<DoctorCertificateVoucher, Long> implements IDoctorCertificateVoucherDao {


    /**
     * @Author Ldl
     * @Date 2017年8月4日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @see IDoctorCertificateVoucherDao#findDoctorCertificateVoucherByDoctorId(java.lang.Long)
     */
    @Override
    public DoctorCertificateVoucher findDoctorCertificateVoucherByDoctorId(Long doctorId) {
        DetachedCriteria criteria = this.createDetachedCriteria();
        criteria.add(Restrictions.eq("doctorId", doctorId));
        return this.findByCriteriaUnique(criteria);
    }

}
