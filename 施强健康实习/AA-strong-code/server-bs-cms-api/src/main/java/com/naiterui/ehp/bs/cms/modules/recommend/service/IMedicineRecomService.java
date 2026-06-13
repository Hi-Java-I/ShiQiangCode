package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.naiterui.ehp.bp.bo.b2c.cms.MedicineRecomBO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.chinese.model.PageVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomAddVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomEditVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.MedicineRecomQueryVO;

public interface IMedicineRecomService {

    PageVO<MedicineRecomBO> list(PageParamsVO pageParamsVO, MedicineRecomQueryVO queryVO) throws BusinessException;

    void add(MedicineRecomAddVO addVO) throws BusinessException;

    void update(MedicineRecomEditVO editVO) throws BusinessException;

    void del(Long id) throws BusinessException;
}
