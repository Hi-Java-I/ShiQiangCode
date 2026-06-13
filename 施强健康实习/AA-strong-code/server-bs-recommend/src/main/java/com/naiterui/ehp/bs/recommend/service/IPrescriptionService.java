package com.naiterui.ehp.bs.recommend.service;


import com.drstrong.health.common.dto.ApplicationRecordDTO;
import com.drstrong.health.common.response.bd.PatientPrescriptionInfoVO;
import com.drstrong.health.common.request.prescription.MergeRecomListRequest;
import com.drstrong.health.common.vo.MedicineDetailVO;
import com.drstrong.health.common.vo.recom.MergeRecomListResultVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.response.prescription.ReasonablePharmacyResponse;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.controller.request.QueryRecommendDetailRequest;
import com.naiterui.ehp.bs.recommend.dto.ChineseMedicationDTO;
import com.naiterui.ehp.bs.recommend.dto.MallPrescriptionBaseInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.mall.MallPrescriptionCartVO;
import com.naiterui.ehp.bs.recommend.vo.mall.RecommendDetailVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PatientPrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.OnlinePrescriptionVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 处方笺相关service
 *
 * @version 2017年7月26日 by wangchuan
 * @Description
 */
public interface IPrescriptionService {

    /**
     * 获取初始化页面初始化信息
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    PrescriptionVO getPrescription(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 【用户中心】 获取处方初始化信息
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     */
    PrescriptionVO getPrescriptionByUserCenter(Long doctorId, Long patientId) throws BusinessException;

    /**
     * 处方笺详情
     *
     * @param doctorId    医生ID
     * @param patientId   患者ID
     * @param recommendId 推荐单ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description 历史处方和V2.9之后新处方
     * @author wangchuan
     * @Date 2017年7月28日
     * @since V2.9.0
     */
    PrescriptionDetailVO getPrescriptionDetailForDoctor(Long doctorId, Long patientId, Long recommendId, Boolean showExpire,String _v) throws BusinessException;

    /**
     * 获取患者端处方详情
     * IPrescriptionService.getPrescriptionDetailForPatient()
     *
     * @param doctorId
     * @param patientId
     * @param recommendId
     *
     * @return
     *
     * @throws BusinessException
     * @Date 2018年1月8日
     * @since 2.14
     */
    PatientPrescriptionVO getPrescriptionDetailForPatient(Long doctorId, Long patientId, Long recommendId) throws BusinessException;


    PatientPrescriptionVO getPrescriptionDetailForPatientByUserCenter(Long doctorId, Long ucPatientId, Long recommendId) throws BusinessException;

    PrescriptionDetailVO getPrescriptionDetailByIdOrNumber(Long prescriptionId, String serialNumber) throws BusinessException;


    PageVO<MedicationRecomVO> getListByPatient(Long patientId, Integer page, Integer num ,Integer queryType);


    PageVO<MedicationRecomVO> getListByPatientUserCenter(ListRecommendByParamDTO listRecommendByParamDTO);

    List<MedicationRecomVO> getListByPatientUserCenterList(ListRecommendByParamDTO listRecommendByParamDTO);

    PageVO<ApplicationRecordVO> getListApplicationRecord(ApplicationRecordDTO applicationRecordDTO);

    PageVO<MedicationRecomVO> getListByPatientDoctorAssistant(Long ucPatientId, Integer page, Integer num ,Integer queryType);


    List<MedicationRecomVO> getListByPatientAndStatus(Long patientId, Integer status);

    List<MedicationRecomVO> getToPayList(Long patientId, Integer status);

    DoctorCartRecomVO getNoPayList(Long patient) throws BusinessException;

    PageVO<MedicationRecomVO> getNoPayList(Long patient, Integer page, Integer num);

    PageVO<DoctorRecomVO> getNoPayListRmCart(Long patientId, Integer page, Integer num);

    PageVO<MedicationRecomVO> getPayList(Long patientId, Integer page, Integer num);

    List<DoctorRecomVO> groupByDoctor(Set<Long> recomIds);

    List<MallPrescriptionCartVO> mallGroupByDoctor(Set<Long> recomIds, boolean needQueryLatestPrice);

    void updateRecomDetailPrice(Long skuId, Integer price);

    void recoverRecomStatus();

    /**
     * 该方法和
     *  com.naiterui.ehp.bs.recommend.service.impl.PrescriptionServiceImpl#getPrescriptionDetailByIdOrNumber(java.lang.Long, java.lang.String)
     *      功能完全重复,目前已经兼容处理,这个接口作废
     * @author liuqiuyi
     * @date 2022/12/2 14:31
     */
    @Deprecated
    PrescriptionDetailVO getPrescriptionDetailByNote(String serialNumber) throws BusinessException;

    PageVO<OnlinePrescriptionVO> getOnlinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO);

    /**
     * 线上处方列表
     */
    List<OnlinePrescriptionVO> getOnlinePrescriptionListByRecommendIdList(List<Long> recommendIdList);

    List<OrderInfoVO> buildOrderInfoVOList(List<OrderInfoDTO> orderInfoDtoList, Long recommendId, Integer recommendType);

    List<PostSaleRelatedVO> buildPostSaleRelatedVOList(List<OrderInfoVO> orderInfoVOList, List<OrderInfoDTO> orderInfoDtoList, Long recommendId, Integer recommendType);

    /**
     * 根据处方id获取患者信息
     *
     * @param recommendId 处方id
     * @return 患者信息
     * @author liuqiuyi
     * @date 2022/6/1 10:53
     */
    PrescriptionVO getPrescriptionByRecommendId(Long recommendId);


    /**
     * 中药药材信息
     * @param skuIds
     * @return
     */
    List<ChineseMedicationDTO> getChineseMedication(List<Long> skuIds);

    /**
     * 签名异常处方补签
     * @return
     */
    void recomSignRetry() throws BusinessException;

    /**
     * 签名异常处方补签
     * @return
     */
    @Deprecated
    void mqRecomSignRetry(Long recomId) throws BusinessException;


    /**
     * 处方基本信息
     * @param serialNumbers
     * @return
     */
    List<MallPrescriptionBaseInfoDTO> getPrescriptionBaseInfo(List<String> serialNumbers);

    /**
     * 判断是否为协定方
     * @param recommendId
     * @return
     */
    boolean isProtocolPrescription(Long recommendId);

    /**
     * 根据处方id或者编号，查询基本信息
     *
     * @author liuqiuyi
     * @date 2023/10/25 9:36
     */
    List<MallPrescriptionBaseInfoDTO> queryRecommendBaseInfo(QueryRecommendDetailRequest queryRecommendBaseRequest);

    /**
     * 查询处方的详情
     * <p/> 包含 中西药处方、健康辅助方
     *
     * @author liuqiuyi
     * @date 2023/8/25 17:44
     */
    RecommendDetailVO queryRecommendDetailByIds(QueryRecommendDetailRequest queryRecommendDetailRequest);
    List<Long> getRecomByOrderSn(String orderSn);

    PageVO<UnitePrescriptionVO> getPtUnitePrescriptionList(Long userId, PageParamVO pageParamVO);

    /**
     * 医生端 - 患者信息 - 处方记录 - 线上处方
     *
     * @author liuqiuyi
     * @date 2024/9/12 20:38
     */
    PageVO<RecomLiteVO> v2GetOnlinePrescriptionList(PrescriptionDTO prescriptionDTO, PageParamVO pageParamVO);

    void repairNoBuyMedicinePolicy(String prescriptionSn);


    /**
     * 签名异常处方补签
     * @return
     */
    void newRecomSignRetry(Long recomId) throws BusinessException;

    /**
     * 通过父处方编号查询
     * @param parentSns
     * @return
     */
    List<PatientPrescriptionInfoVO> getPreListByParentSns(Set<String> parentSns);

    PageVO<MergeRecomListResultVO> mergeRecomPage(MergeRecomListRequest mergeRecomListRequest);

    /**
     * 问诊列表查询处方信息
     *
     * @author liuqiuyi
     * @date 2025/8/21 20:17
     */
    List<QueryEffectiveRecommendVO> queryRecommendByIds(ListRecommendByParamDTO listRecommendByParamDTO);

    /**
     * 检查医患是否存在未支付处方
     *
     * @param ucPatientId
     * @param ucDoctorIdList
     * @return
     */
    Map<Long, Boolean> checkHasNoPayRecom(Long ucPatientId, List<Long> ucDoctorIdList);

    List<ReasonablePharmacyResponse> checkReasonable(Long doctorId, RecomParamVO vo);

    Map<String, List<MedicineDetailVO>> getTreatmentPlanGoodsInfo(List<String> instanceSnList);
}
