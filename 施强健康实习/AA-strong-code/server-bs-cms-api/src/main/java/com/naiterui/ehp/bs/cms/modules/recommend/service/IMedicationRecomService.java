package com.naiterui.ehp.bs.cms.modules.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.recommend.entity.MedicationRecom;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.*;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineDetail;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface IMedicationRecomService extends IService<MedicationRecom> {

    /**
     * 分页查询处方列表
     *
     * @param pageParamsVO
     * @param medicationRecom
     *
     * @return
     */
    PageVO<MedicationRecomVO> queryPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom) throws BusinessException;
    /**
     * 分页查询处方列表
     *
     * @param pageParamsVO
     * @param medicationRecom
     *
     * @return
     */
    PageVO<MedicationRecomVO> queryIncludedPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom);
    /**
     * 分页查询健康辅助方列表
     *
     * @param pageParamsVO
     * @param medicationRecom
     *
     * @return
     */
    PageVO<MedicationRecomVO> queryHealthPage(PageParamsVO pageParamsVO, MedicationRecomVO medicationRecom);

    /**
     * 查询处方详情
     *
     * @param recomId
     *
     * @return
     */
    MedicationRecomDetailVO queryDetail(Long recomId);
    StringBuilder getUsageStr(MedicationRecomDetailVO detailVO);
    List<MedicineDetail> getMedicineDetails(MedicationRecomDetailVO detailVO);
    HealthPrescriptionVO queryHealthDetail(Long recomId);

    List<MedicineDetail> getMedicineDetailsOld(MedicationRecomDetailVO detailVO);

    VerifyIdentityVO verifyIdentity(Long userId);

    void setIdentity(Long userId, Long pharmacistId, String idCard) throws BusinessException;

    void audit(Long userId, Long recomId, Integer status, String remark, Integer force, String signPwd) throws BusinessException;

    MedicationRecomDetailVO queryincludedDetail(Long recomId, Integer instanceBusinessType);

    void export(PageParamsVO pageParamsVO, MedicationRecomVO recom, HttpServletResponse response) throws Exception;
}
