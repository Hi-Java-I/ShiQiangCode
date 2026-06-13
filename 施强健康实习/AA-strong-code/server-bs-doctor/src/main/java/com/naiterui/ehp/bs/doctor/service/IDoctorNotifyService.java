package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.vo.PatientDrungVO;


public interface IDoctorNotifyService {

    PageVO<PatientDrungVO> getPatientDrung(Long doctorId, String notifyId, PageParamVO pageParamVO) throws BusinessException;

}
