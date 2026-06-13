package com.naiterui.ehp.bs.patient.service;

import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.vo.search.ExpertVO;

public interface IDoctorSearchService {
    /**
     * 搜索医生
     * @Author fanjiandong
     * @Date 2016年7月27日
     * @since 1.0.0
     * @param keyword
     * @param departmentId
     * @param servingType
     * @param pageVo
     * @return
     */
	PageVO<ExpertVO> getReserveDoctorExpertPage(Long patientId, String keyword, Integer departmentId, Integer cityId, Integer servingType,
            PageParamVO pageVo) throws BusinessException;

}
