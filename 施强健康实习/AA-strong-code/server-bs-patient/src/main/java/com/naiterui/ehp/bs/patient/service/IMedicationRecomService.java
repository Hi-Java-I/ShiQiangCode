package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.vo.consult.MedicationRecomVO;

/**
 * 推荐用药业务接口
 * @author Amber
 * @since 1.0.0
 */
public interface IMedicationRecomService {

    /**
     * 分页获取推荐用药记录
     * IMedicationRecomService.getRecomDrugList()
     * @Author Amber
     * @Date 2016年1月16日
     * @since 1.0.0
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param pageParam
     * @return
     * @throws BusinessException
     */
    PageVO<MedicationRecomVO> getRecomDrugList(Long patientId, Long doctorId, Long consultId, PageParamVO pageParam) throws BusinessException;

}
