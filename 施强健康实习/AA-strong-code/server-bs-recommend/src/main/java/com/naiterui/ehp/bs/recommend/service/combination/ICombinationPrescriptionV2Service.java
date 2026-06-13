package com.naiterui.ehp.bs.recommend.service.combination;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.vo.prescription.CombinationRecommendDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.naiterui.ehp.bs.recommend.bean.combination.CombinationPrescriptionEntity;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.dto.prescription.CombinationPrescriptionItemDTO;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/6/25 17:05
 * @ClassName: ICombinationPrescriptionV2Service
 * @Description : 推荐方Service
 */
public interface ICombinationPrescriptionV2Service extends IService<CombinationPrescriptionEntity> {

    // --------------------------------------------------------------------推荐方相关方法--------------------------------------------------------------------

    /**
     * 开方页——推荐方列表
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    List<PrescriptionRecommendedVO> combinationRecommendedList(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 开方页——更多——推荐方分页列表
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    IPage<PrescriptionRecommendedVO> combinationRecommendedPage(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 空中药房——推荐方列表
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    IPage<PrescriptionRecommendedVO> queryCombinationPageForAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * CMS——排序预览——推荐方分页列表
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    List<PrescriptionRecommendedVO> combinationRecommendedListToCMS(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 推荐方详情
     *
     * @param businessType
     * @param combinationSn
     * @param checkCombinationFlag
     * @param ucDoctorId
     * @return
     */
    CombinationRecommendDetailVO combinationRecommendedDetail(Integer businessType, String combinationSn, Boolean checkCombinationFlag, Long ucDoctorId);

    /**
     * 空中药房搜索——推荐方
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    IPage<PrescriptionRecommendedVO> searchCombinationPrescriptionPageByAirPharmacy(PrescriptionRecommendedReq prescriptionRecommendedReq);

    /**
     * 处理治疗方案药品
     *
     * @param relations
     * @return
     */
    List<CombinationPrescriptionItemDTO> buildCombinationPrescriptionItems(List<PrescriptionInstanceRelation> relations);
}
