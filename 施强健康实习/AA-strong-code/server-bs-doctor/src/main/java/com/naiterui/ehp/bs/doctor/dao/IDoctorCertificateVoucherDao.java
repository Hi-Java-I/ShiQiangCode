/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DoctorCertificateVoucher;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * @author Ldl 
 * @since 1.0.0
 */
public interface IDoctorCertificateVoucherDao extends IEntityDao<DoctorCertificateVoucher, Long> {


    DoctorCertificateVoucher findDoctorCertificateVoucherByDoctorId(Long doctorId);

}
