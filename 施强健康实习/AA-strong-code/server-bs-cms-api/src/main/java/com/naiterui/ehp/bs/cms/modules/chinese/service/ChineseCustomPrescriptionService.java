package com.naiterui.ehp.bs.cms.modules.chinese.service;

import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.cms.modules.chinese.vo.CommonPrescriptonQueryVO;


public interface ChineseCustomPrescriptionService {

    /**
     * 中药常用方分页列表
     */
    PageVO<CMSChineseCustomPrescriptionVO> queryPage(CommonPrescriptonQueryVO commonPrescriptonQueryVO);
}
