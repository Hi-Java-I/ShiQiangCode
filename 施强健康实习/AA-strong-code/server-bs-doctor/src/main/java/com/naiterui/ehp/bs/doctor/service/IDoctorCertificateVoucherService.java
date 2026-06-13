/**
 *
 */
package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.DoctorCertificateVoucher;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.certification.DoctorCertificateVoucherVO;
import com.naiterui.ehp.bs.doctor.vo.certification.DoctorRecordDTO;

/**
 * @author Ldl
 * @since 1.0.0
 */
public interface IDoctorCertificateVoucherService {



    /**
     * 根据医生ID查询最后申请证书登记的手机号
     * IDoctorCertificateVoucherService.getLastCertificationPhone()
     * @Author Ldl
     * @Date 2017年8月1日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    String getLastCertificationPhone(Long doctorId);

    /**
     * 根据医生Id查询备案、证书相关信息
     * IDoctorCertificateVoucherService.getDoctorRecordInfo()
     * @Author Ldl
     * @Date 2017年8月7日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    DoctorRecordDTO getDoctorRecordInfo(Long doctorId) throws BusinessException;


    DoctorRecordDTO getDoctorRecordInfoOnlyName(Long doctorId);
}
