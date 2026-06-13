package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.recom.ImportChinesePrescriptionInfoVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.CMSChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionDelVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionQueryVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomPrescriptionUpdateVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.sub.ChineseCustomPrescriptionSubVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;

import java.util.List;

/**
 * 中医常用方service
 */
public interface IChineseCustomPrescriptionService {

    /**
     * 添加中医常用方
     *
     * @param addVO
     * @return
     */
    ResponseVO<Boolean> add(ChineseCustomPrescriptionAddVO addVO) throws BusinessException;

    /**
     * 中医常用方列表
     *
     * @param queryVO
     * @return
     */
    ResponseVO<List<ChineseCustomPrescriptionVO>> list(ChineseCustomPrescriptionQueryVO queryVO);

    /**
     * 中医常用方分页列表
     */
    PageVO<CMSChineseCustomPrescriptionVO> pageList(CommonPrescriptonQueryVO commonPrescriptonQueryVO);

    /**
     * 中医常用方详情
     *
     * @param id
     * @return
     */
    ResponseVO<ChineseCustomPrescriptionDetailVO> detail(Long id);

    ResponseVO<Boolean> update(ChineseCustomPrescriptionUpdateVO updateVO) throws BusinessException;

    ResponseVO<Boolean> updateStatus(ChineseCustomPrescriptionDelVO delVO) throws BusinessException;

    void saveInitDiagnoses();


    /**
     * 导入常用方信息
     *
     * @param id
     * @return
     */
    ImportChinesePrescriptionInfoVO getCustomPrescriptionInfo(Long id);

    PageResult<ChineseCustomPrescriptionSubVO> listV2(com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO queryVO);

    /**
     * 中医常用方列表不分页
     *
     * @param queryVO
     * @return
     */
    List<ChineseCustomPrescriptionSubVO> listV3(com.drstrong.health.common.vo.prescription.ChineseCustomPrescriptionQueryVO queryVO);
}
