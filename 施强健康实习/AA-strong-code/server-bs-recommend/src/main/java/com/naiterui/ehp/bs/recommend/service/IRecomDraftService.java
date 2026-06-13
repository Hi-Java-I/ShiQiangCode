package com.naiterui.ehp.bs.recommend.service;



import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.vo.draft.DraftBoxParamVO;
import com.naiterui.ehp.bs.recommend.vo.draft.DraftBoxVO;

public interface IRecomDraftService {

    /**
     * 获取草稿箱信息
     * @param doctorId
     * @param paramVO
     * @since 3.5.0
     * @return
     * @throws BusinessException
     */
    DraftBoxVO getDraftInfo(Long doctorId,DraftBoxParamVO draftBoxParamVO) throws BusinessException ;
    

}
