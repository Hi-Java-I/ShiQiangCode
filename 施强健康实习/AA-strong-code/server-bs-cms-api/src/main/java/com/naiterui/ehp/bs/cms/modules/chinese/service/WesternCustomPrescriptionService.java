package com.naiterui.ehp.bs.cms.modules.chinese.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;

public interface WesternCustomPrescriptionService {

    /**
     * 西药常用处方分页列表
     * @param commonPrescriptonQueryVO
     * @return
     */
    PageVO<CommonPrescriptionVO> queryCommonPrescriptionPage(CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException;
}
