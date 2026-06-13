package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.drstrong.health.common.request.QueryEffectiveRateReq;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.constant.DBName;

import java.util.List;
import java.util.Map;

@DS(DBName.CLICKHOUSE)
public interface AdsHuihuiEffectResultStatService {
    List<EffectiveRateVO> selectDiagnosisEffectiveRate(QueryEffectiveRateReq queryEffectiveRateReq);

    List<EffectiveRateVO> selectMedicineEffectiveRate(List<String> skuCodes);

    List<EffectiveRateVO> selectCombinationEffectiveRate(List<String> combinationSns);

    List<EffectiveRateVO> selectDiagnosisToMedicineEffectEffectiveRate(List<DiagnosisVO> diagnosisVOs, List<String> skuCodes);

    List<EffectiveRateVO> selectParentSnEffectiveRate(List<String> parentSn);

    EffectiveRateVO selectRecommendEffectiveRate(String prescriptionSn, List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOS, List<PrescriptionVO> prescriptionVOList);

    EffectiveRateVO selectDiagnosisToRecommendEffectiveRate(String prescriptionSn,
                                                           List<String> skuCodes,
                                                           List<DiagnosisVO> diagnosisVOS);

    Map<String, EffectiveRateVO> selectBatchDiagnosisToRecommendEffectiveRate(Map<String, List<String>> prescriptionSkuMap, List<DiagnosisVO> diagnosisVOList);
}
