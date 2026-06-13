package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.vo.consult.PatientMedicationVO;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBuyMedicineVo;

/**
 * 患者够药申请

 * @version 2016年4月20日 下午2:45:20 by linhf
 */
public interface IPatientMedicationService {

    /**
     * 查询患者够药申请记录
     * @Description
     *              IPatientMedicationService.getBuyMedicationList()
     * @Author linhf
     * @Date 2016年4月20日
     * @since 1.0.0
     * @param param
     * @param pageParamVO
     * @return
     */
    PageVO<PatientMedicationVO> getBuyMedicationList(PatientBuyMedicineVo param, PageParamVO pageParamVO) throws BusinessException;
}
