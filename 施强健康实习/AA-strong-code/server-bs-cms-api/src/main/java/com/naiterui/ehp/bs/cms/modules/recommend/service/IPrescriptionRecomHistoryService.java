package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.PrescriptionRecomHistory;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomChineseDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomDetailVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomHistoryVO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.PrescriptionRecomQueryVO;

/**
* 处方推荐修改历史记录表
*
* @author zzw
* @date 2021-11-02 15:35:19
*/

public interface IPrescriptionRecomHistoryService extends IService<PrescriptionRecomHistory>{

    /**
     * 分页获取推荐修改历史
     * @param pageParamsVO
     * @param prescriptionRecomQueryVO
     * @return
     */
    PageVO<PrescriptionRecomHistoryVO> getListPage(PageParamsVO pageParamsVO, PrescriptionRecomQueryVO prescriptionRecomQueryVO) throws BusinessException;

    /**
     * 获取西药推荐方日志详情
     * @param recomId
     * @param id
     * @return
     * @throws BusinessException
     */
    PrescriptionRecomDetailVO detail(Long recomId, Long id) throws BusinessException;

    /**
     * 获取中药推荐方日志详情
     * @param recomId
     * @param id
     * @return
     * @throws BusinessException
     */
    PrescriptionRecomChineseDetailVO chineseDetail(Long recomId, Long id) throws BusinessException;
}