package com.naiterui.ehp.bs.recommend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.finance.model.request.policy.PlatformPolicyListSkuCodeRequest;
import com.drstrong.health.finance.model.response.policy.PlatformPolicyListResponse;
import com.naiterui.ehp.bs.recommend.bean.*;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.bo.MatchRecommendSkuBO;
import com.naiterui.ehp.bs.recommend.dto.prescription.DiagnosisSimpleInfo;
import com.naiterui.ehp.bs.recommend.dto.prescription.DrPrescriptionRecommendListDTO;
import com.naiterui.ehp.bs.recommend.vo.dto.PrescriptionRecomDTO;
import com.naiterui.ehp.bs.recommend.vo.recom.SkuAmountVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.ChinesePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.CommonPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

@Mapper
public interface PrescriptionRecommendMapper extends BaseMapper<PrescriptionRecomEntity> {

    List<DiagnosisSimpleInfo> selectChineseDiagnosesByIds(@Param("ids") List<Long> ids);

    List<DiagnosisSimpleInfo> selectWesternDiagnosesByIds(@Param("ids") List<Long> ids);

    //IPage<RecommendPrescriptionVO> selectByImportPrescriptionRequest(@Param("importPrescriptionRequest") ImportPrescriptionRequest importPrescriptionRequest, IPage<RecommendPrescriptionVO> page);

    List<RecommendPrescriptionVO> getPrescriptionRecomIdList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                             @Param("agencyIdList") List<Integer> agencyIdList,
                                                             @Param("pageStart") Integer pageStart,
                                                             @Param("pageSize") Integer pageSize,
                                                             @Param("recomType") Integer recomType,
                                                             @Param("size") Integer size);

    List<RecommendPrescriptionVO> getPrescriptionRecomIdNoPageList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                             @Param("agencyIdList") List<Integer> agencyIdList,
                                                             @Param("recomType") Integer recomType,
                                                             @Param("size") Integer size);

    List<ChinesePrescriptionVO> getChinesePrescriptionRecomIdList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                  @Param("pageStart") Integer pageStart,
                                                                  @Param("pageSize") Integer pageSize,
                                                                  @Param("recomType") Integer recomType,
                                                                  @Param("size") Integer size,
                                                                  @Param("agencyId")Integer agencyId);


    List<ChinesePrescriptionVO> getAllChinesePrescriptionRecomIdList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                  @Param("pageStart") Integer pageStart,
                                                                  @Param("pageSize") Integer pageSize,
                                                                  @Param("recomType") Integer recomType,
                                                                  @Param("agencyId")Integer agencyId);
    Integer getChinesePrescriptionRecomIdCount(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                               @Param("recomType") Integer recomType,
                                               @Param("size") Integer size);

    Integer getPrescriptionRecomIdCount(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                       @Param("agencyIdList") List<Integer> agencyIdList,
                                       @Param("recomType") Integer recomType);

    List<PrescriptionRecomDTO> getPrescriptionRecomListByIdList(@Param("idList") List<Long> idList);

    List<PrescriptionRecomDTO> getPrescriptionRecomListByIdListAndDoctorId(@Param("idList") List<Long> idList, @Param("doctorId") Long doctorId);

    PrescriptionRecomDTO getPrescriptionRecomById(@Param("id") Long id, @Param("recomType") Integer recomType);

    List<PrescriptionRecomDiagnosis> getDiagnosesByRecomIdList(@Param("recomIdList") List<Long> recomIdList);

    List<PrescriptionRecomDiagnosis> getDiagnosesByRecomId(@Param("recomId") Long recomId);

    List<PrescriptionRecomDetail> getDetailsByRecomIdList(@Param("recomIdList") List<Long> recomIdList);


    List<PrescriptionRecomDetail> getDetailsByRecomSnList(@Param("recomSnList") Set<String> recomSnList);

    List<PrescriptionRecomDetail> getAllDetailsByRecomIdList(@Param("recomIdList") List<Long> recomIdList);

    List<PrescriptionRecomDetail> getDetailsByRecomId(@Param("recomId") Long recomId);

    List<MedicationRecom> getHistoryRecomByDoctorIdAndPatientId(@Param("recomType") Integer recomType,
                                                                @Param("doctorId") Long doctorId,
                                                                @Param("patientId") Long patientId,
                                                                @Param("pageStart") Integer pageStart,
                                                                @Param("pageSize") Integer pageSize);

    List<MedicationRecom> getHistoryRecomByDoctorIdAndUcPatientId(@Param("recomType") Integer recomType,
                                                                @Param("doctorId") Long doctorId,
                                                                @Param("ucPatientId") Long ucPatientId,
                                                                @Param("pageStart") Integer pageStart,
                                                                @Param("pageSize") Integer pageSize);

    List<MedicationRecom> getHistoryRecomByDoctorIdAndUcPatientIdAndAgencyId(@Param("recomType") Integer recomType,
                                                                  @Param("doctorId") Long doctorId,
                                                                  @Param("ucPatientId") Long ucPatientId,
                                                                  @Param("agencyId") Integer agencyId,
                                                                  @Param("pageStart") Integer pageStart,
                                                                  @Param("pageSize") Integer pageSize);


    MedicationRecom getHistoryRecomByDoctorIdAndPatientIdAndId(@Param("recomType") Integer recomType,
                                                               @Param("doctorId") Long doctorId,
                                                               @Param("patientId") Long patientId,
                                                               @Param("id") Long id);

    MedicationRecom getHistoryRecomByDoctorIdAndUcPatientIdAndId(@Param("recomType") Integer recomType,
                                                               @Param("doctorId") Long doctorId,
                                                               @Param("ucPatientId") Long ucPatientId,
                                                               @Param("id") Long id);

    Integer getHistoryRecomCountByDoctorIdAndPatientId(@Param("recomType") Integer recomType,
                                                                @Param("doctorId") Long doctorId,
                                                                @Param("patientId") Long patientId);

    Integer getHistoryRecomCountByDoctorIdAndUcPatientId(@Param("recomType") Integer recomType,
                                                       @Param("doctorId") Long doctorId,
                                                       @Param("ucPatientId") Long ucPatientId);


    List<CommonPrescriptionVO> getCommonPrescriptionIdList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                           @Param("doctorId") Long doctorId,
                                                           @Param("pageStart") Integer pageStart,
                                                           @Param("pageSize") Integer pageSize,
                                                           @Param("size") Integer size,
                                                           @Param("commonKeyWord") String commonKeyWord);

    List<ChinesePrescriptionVO> getChineseCommonPrescriptionIdList(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                           @Param("doctorId") Long doctorId,
                                                           @Param("pageStart") Integer pageStart,
                                                           @Param("pageSize") Integer pageSize,
                                                           @Param("size") Integer size,
                                                           @Param("commonKeyWord") String commonKeyWord);

    List<ChinesePrescriptionVO> getChineseCommonPrescriptionIdListWithoutDiagnosisIdList(@Param("doctorId") Long doctorId,
                                                                   @Param("pageStart") Integer pageStart,
                                                                   @Param("pageSize") Integer pageSize,
                                                                   @Param("commonKeyWord") String commonKeyWord);

    List<CommonPrescriptionVO> getCommonPrescriptionByDoctorId(@Param("doctorId") Long doctorId,
                                                               @Param("pageStart") Integer pageStart,
                                                               @Param("pageSize") Integer pageSize,
                                                               @Param("commonKeyWord") String commonKeyWord);

    DrCommonPrescription getCommonPrescriptionByDoctorIdAndId(@Param("doctorId") Long doctorId, @Param("id") Long id);

    Integer getCommonPrescriptionIdCount(@Param("doctorId") Long doctorId);

    Integer getChineseCommonPrescriptionIdCount(@Param("doctorId") Long doctorId);

    List<DrCommonPrescriptionDiagnosis> getCommonPrescriptionDiagnosesByIdList(@Param("idList") List<Long> idList);

    List<ChineseCustomPrescriptionDiagnosis> getChineseCustomPrescriptionDiagnosesByIdList(@Param("idList") List<Long> idList);

    List<DrCommonPrescriptionDetail> getCommonPrescriptionDetailsByIdList(@Param("idList") List<Long> idList);

    void addFrequency(@Param("id") Long prescriptionId);

    void addFrequencyByPrescriptionSn(@Param("prescriptionSn") String prescriptionSn);

    List<Long> getAllEffectiveSkuIdsByAgencyId(@Param("agencyId") Integer agencyId);

    List<SkuAmountVO> getAllSkuAmount(@Param("skuIds") Set<Long> skuIds);

    PrescriptionRecom getPresRecomInfoById(@Param("id") Long id);

    @Deprecated
    List<RecommendPrescriptionVO> getSuggestWesternPrescriptionRecom(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                     @Param("agencyIdList") List<Integer> agencyIdList,
                                                                     @Param("recomType") Integer recomType,
                                                                     @Param("effective") Integer effective
    );

    List<RecommendPrescriptionVO> getSuggestWesternPrescriptionRecomV2(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                       @Param("agencyIdList") List<Integer> agencyIdList,
                                                                       @Param("effective") Integer effective
    );

    List<RecommendPrescriptionVO> getSuggestWesternPrescriptionRecomV3(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                       @Param("agencyIdList") List<Integer> agencyIdList,
                                                                       @Param("doctorId") Long doctorId,
                                                                       @Param("ucDoctorId") Long ucDoctorId);

    List<RecommendPrescriptionVO> getSuggestPrescriptionRecom(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                     @Param("agencyIdList") List<Integer> agencyIdList);
    MedicationRecom getHistoryRecomBySerialNumber(@Param("serialNumber") String serialNumber);


    PrescriptionRecom getPrescriptionRecomByPrescriptionSn(@Param("prescriptionSn") String prescriptionSn);

    List<PrescriptionRecom> selectListIdList(@Param("idList") List<Long> idList);

    List<RecommendPrescriptionVO> recommendedList(@Param("request") QueryrPrescriptionListReq queryrPrescriptionListReq);

    IPage<PrescriptionRecomEntity> getPrescriptionRecomListByDTO(Page<?> page, @Param("dto") DrPrescriptionRecommendListDTO dto);

    List<RecommendPrescriptionVO> getPrescriptionRecommendedByPrescriptionSns(@Param("prescriptionSns") List<String> prescriptionSns);


    /**
     * 全匹配(种类一致、数量一致)
     * @param matchRecommendSkus
     * @return
     */
    List<RecommendPrescriptionVO> getAllMatchPrescriptionRecommendBySku(@Param("skus") List<MatchRecommendSkuBO> matchRecommendSkus);

    /**
     * 查出符合药品种类的所有推荐方
     * @param matchRecommendSkus
     * @return
     */
    List<RecommendPrescriptionVO> getMatchPrescriptionRecommendByDrugType(@Param("skus") List<MatchRecommendSkuBO> matchRecommendSkus);

    IPage<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(Page<PlatformPolicyListResponse> page, @Param("request") PlatformPolicyListSkuCodeRequest request);

    List<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(@Param("request") PlatformPolicyListSkuCodeRequest request);

    List<PlatformPolicyListResponse> getBaseInfoBySkuCodeList(@Param("skuCodeList") List<String> skuCodeList);

    /**
     * 查询医生推荐处方带分类
     *
     * @param pageParam
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    IPage<PrescriptionRecomEntity> getPrescriptionRecomListByDTOV2(Page<PrescriptionRecomEntity> pageParam, com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);

    /**
     * 平台推荐处方
     *
     * @param pageParam
     * @param dto
     * @return
     */
    IPage<PrescriptionRecomEntity> platformPrescriptionRecomList(Page<PrescriptionRecomEntity> pageParam, @Param("dto") DrPrescriptionRecommendListDTO dto);

    Integer batchUpdateCategoryById(@Param("categoryIds") List<Long> categoryIds, @Param("id") Long id);

    List<PrescriptionRecomEntity> selectListByPrescriptionSns(@Param("prescriptionSns") List<String> prescriptionSns);

}
