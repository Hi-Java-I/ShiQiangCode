package com.naiterui.ehp.bs.recommend.service;

import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.vo.prescription.MedicineUsageDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.product.model.dto.product.RecommendedPackageVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author huangpeng
 * @description RecommendedPackageService
 * @since 2024/7/24
 */

public interface RecommendedMedicineService {

    Boolean checkVesion();

    void getRecommendMedicineList(Map<String, List<PrescriptionRecommendedVO>> recommendRelationMap, Map<Integer, List<PrescriptionBusinessRelation>> relationBusinessMap);

    List<PrescriptionRecommendedVO> getRecommendMedicineList(QueryrPrescriptionListReq queryrPrescriptionListReq);

    List<PrescriptionVO> getRecommendPackageList(ImportPrescriptionRequest importPrescriptionRequest);

    List<RecommendedPackageVO> getRecommendedPackageVO(Set<Long> diagnosisIdList, Integer agencyId);

    List<RecommendPrescriptionVO> getRecommendPackageList(PrescriptionRecommendSumQueryVO prescriptionRecommendSumQueryVO);

    void checkUsePrescription(Integer businessType, String prescriptionSn);

    PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(Integer businessType, String prescriptionSn, Integer quantity, PrescriptionBusinessRelation.UsageDosage usageDosage);

    String getUsageInfo(MedicineUsageDetailVO medicineUsageEntity, PrescriptionBusinessRelation.UsageDosage usageDosage, Integer count);

}
