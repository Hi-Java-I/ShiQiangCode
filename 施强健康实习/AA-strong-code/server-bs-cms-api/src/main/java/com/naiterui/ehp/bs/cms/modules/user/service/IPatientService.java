package com.naiterui.ehp.bs.cms.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.entity.Patient;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientDetailsVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.PatientPageVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.patient.CancelPatientLogVo;

public interface IPatientService extends IService<Patient> {

    PageVO<PatientPageVO> queryPage(PageParamsVO pageParamsVO, PatientPageVO patientVO);

    PatientDetailsVO getPatientDetailsVO(Long patientId);

    PageVO<CancelPatientLogVo> cancelPatientLogPage(String phone, Integer page, Integer pageSize);
}
