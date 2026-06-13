package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.request.QueryRecommendPrescriptionSortReq;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.finance.model.request.policy.PlatformPolicyListSkuCodeRequest;
import com.drstrong.health.finance.model.response.policy.PlatformPolicyListResponse;

import java.util.List;

/**
 * @author huangpeng
 * @description RecommendedPrescriptionService
 * @since 2024/8/14
 */

public interface RecommendedPrescriptionService {

    PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(Integer businessType, String prescriptionSn, Integer quantity, Long patientId, Boolean queryUniteMedicineFlag, Long ucDoctorId, Long associatedId);

    List<PrescriptionRecommendedVO> recommendedList(PrescriptionRecommendedReq prescriptionRecommendedListReq);

    IPage<PrescriptionRecommendedVO> recommendedPage(PrescriptionRecommendedReq prescriptionRecommendedListReq);

    Integer getRecommendedPrescriptionSort(QueryRecommendPrescriptionSortReq queryRecommendPrescriptionSortReq);

    void checkUsePrescription(Integer businessType, String prescriptionSn);

    String initPolicyTypeRecommendAndPrescription();

    PageResult<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(PlatformPolicyListSkuCodeRequest request);

    List<PlatformPolicyListResponse> getBaseInfoBySkuCodeList(List<String> skuCodeList);
}
