package com.naiterui.ehp.bs.recommend.mapper.prescription;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.prescription.QueryAgreementRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.vo.prescription.PrescriptionSimpleVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.drstrong.health.common.vo.prescription.QueryPagePrescriptionVO;
import com.drstrong.health.finance.model.request.policy.PlatformPolicyListSkuCodeRequest;
import com.drstrong.health.finance.model.response.policy.PlatformPolicyListResponse;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * <p>
 * 处方主表 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
@Mapper
public interface PrescriptionMapper extends BaseMapper<PrescriptionEntity> {

    /**
     * 分页查询
     *
     * @param request
     * @return
     */

    IPage<PrescriptionVO> queryPage(Page<PrescriptionVO> page, @Param("request") QueryPrescriptionRequest request);

    List<PrescriptionVO> queryList(@Param("request") QueryPrescriptionRequest request);


    /**
     * 医生端-协定方分页列表
     *
     * @param request
     * @return
     */

    List<PrescriptionSimpleVO> queryProtocolPrescriptionList( @Param("request") QueryPrescriptionRequest request);


    /**
     * 通过诊断、互联网医院查询推荐协定方
     *
     * @param diagnosisIdList
     * @param agencyIdList
     * @return
     */
    List<RecommendPrescriptionVO> queryRecommendProtocolPrescription(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                     @Param("agencyIdList") List<Integer> agencyIdList,
                                                                     @Param("ucDoctorId") Long ucDoctorId
    );

    /**
     * 通过诊断、互联网医院查询推荐协定方
     *
     * @param diagnosisIdList
     * @param agencyIdList
     * @return
     */
    List<RecommendPrescriptionVO> queryRecommendProtocolPrescriptionV3(@Param("diagnosisIdList") List<Long> diagnosisIdList,
                                                                     @Param("agencyIdList") List<Integer> agencyIdList);

    /**
     * 协定方数量
     *
     * @param request
     * @return
     */
    Integer queryPrescriptionCount(@Param("request") QueryPrescriptionRequest request);


    List<AgreementPrescriptionResponse> queryByAgreementRequest(@Param("request") QueryAgreementRequest queryAgreementRequest);

    void associationById(@Param("prescriptionId") Long prescriptionId,@Param("associationId") String associationId);

    List<PrescriptionVO> queryFirstUsedPrescription();

    List<ProtocolPrescriptionDTO> recommendedList(@Param("request") QueryrPrescriptionListReq queryrPrescriptionListReq);


    List<PrescriptionSimpleVO> queryPrescriptionPriceBySnList(@Param("prescriptionSnList") List<String> prescriptionSnList);


    List<PrescriptionVO> queryPrescriptionInfoByPrescriptionSns(@Param("prescriptionSnList") List<String> prescriptionSns);

    List<QueryPagePrescriptionVO> queryPrescription(@Param("req") QueryPrescriptionReq req);

    IPage<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(Page<PlatformPolicyListResponse> page, @Param("request") PlatformPolicyListSkuCodeRequest request);

    List<PlatformPolicyListResponse> prescriptionRecommendSkuCodeInfoList(@Param("request") PlatformPolicyListSkuCodeRequest request);

    List<PlatformPolicyListResponse> getBaseInfoBySkuCodeList(@Param("skuCodeList") List<String> skuCodeList);

    List<String> queryBySourceTypeAndSourceUcId(@Param("sourceType") Integer sourceType,@Param("sourceUcId") Long sourceUcId);

    List<QueryPagePrescriptionVO> queryPrescriptionV2(@Param("req") QueryPrescriptionReq req);

    List<QueryPagePrescriptionVO> simpleQueryPrescription(@Param("req") QueryPrescriptionReq req);

    List<ProtocolPrescriptionVO> selectListBySnLikeKey(@Param("skuCodeList") List<String> skuCodeList,
                                                       @Param("agencyId") Integer agencyId,
                                                       @Param("keyStr") String keyStr);

    Integer batchUpdateCategoryById(@Param("categoryIds") List<Long> categoryIds, @Param("id") Long id);

    List<PrescriptionVO> queryPrescriptionVOBySnList(@Param("prescriptionSnList") List<String> prescriptionSnList);
}
