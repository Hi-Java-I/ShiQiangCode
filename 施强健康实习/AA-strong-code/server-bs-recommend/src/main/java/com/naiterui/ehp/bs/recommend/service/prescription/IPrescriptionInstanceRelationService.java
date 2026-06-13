package com.naiterui.ehp.bs.recommend.service.prescription;

import cn.hutool.core.lang.Pair;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.dto.prescription.AddInstanceRelationDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.request.prescription.QuerySimpleByInstanceIdRequest;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.prescription.PrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.naiterui.ehp.bp.bo.recommend.PrescriptionSimpleInstanceBO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.dto.XuFangRemindBacklogDTO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 处方实例关联表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-21
 */
public interface IPrescriptionInstanceRelationService extends IService<PrescriptionInstanceRelation> {

    List<PrescriptionInstanceRelation> listByParentSn(String parentInstanceSn);

    List<PrescriptionInstanceRelation> listByParentSn(Set<String> parentInstanceSnList);

    List<PrescriptionInstanceRelation> listParentByParentSn(Set<String> parentInstanceSnList);

    List<PrescriptionInstanceRelation> queryOtherSonInstanceBySn(String instanceSn);

    Boolean allSend(String instanceSn);

    /**
     * 查询处方实例
     *
     * @param instanceId
     * @return
     */
    @Deprecated
    PrescriptionInstanceRelation queryByInstanceId(Long instanceId);

    /**
     * 查询处方实例
     *
     * @param instanceId
     * @return
     */
    PrescriptionInstanceRelation queryByInstanceIdAndInstanceType(Long instanceId, Integer instanceType);

    List<PrescriptionInstanceRelation> queryByInstanceIdsAndInstanceTypes(Set<Long> instanceIds, Set<Integer> instanceTypes, Long ucDoctorId);

    /**
     * 查询处方实例
     *
     * @param instanceSn
     * @return
     */
    PrescriptionInstanceRelation queryByInstanceSn(String instanceSn);


    /**
     * 查询父处方信息
     *
     * @param instanceSns
     * @return
     */
    List<PrescriptionInstanceRelationResponse> queryParentByInstanceSns(Set<String> instanceSns);

    /**
     * 查询处方的父处方开方时间
     *
     * @param instanceSns
     * @return
     */
    Map<String, Long> batchQueryParentSnTime(Set<String> instanceSns);

    /**
     * 查询处方实例
     *
     * @param prescriptionSns
     * @return
     */
    List<PrescriptionInstanceRelation> queryByPrescriptionSns(List<String> prescriptionSns);

    /**
     * 处方实例id查询(recommendId)
     *
     * @param instanceId
     * @return
     */
    PrescriptionInstanceInfoVO queryInstanceInfoByInstanceId(Long instanceId);

    /**
     * 处方实例诊断信息
     *
     * @author liuqiuyi
     * @date 2024/9/3 19:38
     */
    List<PrescriptionInstanceInfoVO> queryInstanceInfoByInstanceId(List<Long> instanceIdList);


    Map<Long, PrescriptionSimpleInstanceBO> querySimpleByInstanceId(List<Long> instanceIdList);

    /**
     * 获取处方状态（包含中西药处方、健康用品）
     *
     * @author liuqiuyi
     * @date 2024/8/24 15:42
     */
    List<PrescriptionSimpleInstanceBO> queryAllSimpleByInstanceId(QuerySimpleByInstanceIdRequest querySimpleByInstanceIdRequest);


    /**
     * 保存推荐处方父实例
     *
     * @param dto
     * @return
     */
    String savePrescriptionParentInstance(AddInstanceRelationDTO dto);

    /**
     * 所有处方默认父实例保存
     * @param dto
     * @return
     */
    String saveDefaultPrescriptionParentInstance(AddInstanceRelationDTO dto);


    /**
     * 保存处方实例关联关系
     *
     * @param recom
     * @param instanceBusinessType
     * @param prescriptionSn
     * @return
     */
    @Deprecated
    void savePrescriptionInstanceRelation(MedicationRecom recom, Integer instanceBusinessType, String prescriptionSn, String parentSn, Integer instanceNum);


    /**
     * 处方实例发送状态
     *
     * @param instanceId
     */
    void updateSendStateByInstanceId(Long instanceId);

    /**
     * 修改发送状态
     *
     * @return Pair.key = 父处方实例信息,Pair.value = 子处方实例信息
     * @param instanceSn
     */
    Pair<PrescriptionInstanceRelation, PrescriptionInstanceRelation> updateSendStateByInstanceSn(String instanceSn);


    /**
     * 推荐处方关联协定方发送
     * @param instanceId
     */
    void combinationPrescriptionSend(Long instanceId);

    Map<String, List<PrescriptionSimpleInstanceBO>> querySimpleByParentSn(List<String> parentSn);

    Map<String, List<PrescriptionSimpleInstanceBO>> queryAllUnionPrescriptionByInstantIds(List<Long> instantIds);

    Map<Long, PrescriptionSimpleInstanceBO> queryByInstance(List<Long> instanceIds);

    /**
     * 修改购买状态
     *
     * @param instanceSn
     */
    PrescriptionInstanceRelation updateBuyStateByInstanceSn(String instanceSn);


    /**
     * 修改售后状态
     *
     * @param instanceSn
     */
    void updatePostSaleStateByInstanceSn(String instanceSn, Integer refundStatus);

    /**
     * 修改售后状态
     *
     * @param instanceId
     */
    void updatePostSaleStateByInstanceId(Long instanceId, Integer refundStatus);


    /**
     * 修改处方实例信息(未购、未作废、未失效)
     *
     * @param prescriptionSn
     */
    void updatePrescriptionInstanceByPrescriptionSn(String prescriptionSn);


    /**
     * 修改处方实例信息(未购、未作废、未失效)
     *
     * @param instanceIds
     */
    void updatePrescriptionInstanceByInstanceIds(Set<Long> instanceIds);

    void updateBuyStateByInstanceIdList(Set<Long> instanceIdList);

    PageResult<UnifiedPrescriptionInstanceInfoVO> getPatientPreInstancePageList(PrescriptionInstanceRequest request);

    List<PrescriptionInstanceRelation> queryByParentInstanceSn(String parentInstanceSn);

    List<PrescriptionInstanceRelation> queryPrescriptionByParentSn(List<String> parentSnList);

    List<String> listParentInstanceRelation(ListRecommendByParamDTO listRecommendByParamDTO);

    List<PrescriptionInstanceRelation> queryByInstanceSns(List<String> InstanceSns);

    List<PrescriptionInstanceRelation> queryByInstanceSnsAndSend(List<String> instanceSns);

    Map<String, Integer> getDoctorUseNumProtocolByPrescriptionSnBatch(List<String> prescriptionSns);

    Map<String, Long> queryConsultIdByInstanceSn(List<String> instanceSnList);

    PrescriptionInstanceRelation queryParentInstanceByUcDoctorIdAndUcPatientId(Long ucDoctorId, Long ucPatientId);

    PrescriptionInstanceRelation getParentInstanceByAdvanceMedicalRecordId(Long advanceMedicalRecordId);

    void updatePatientIdByInstanceSns(List<String> instanceSns, Long patientId, Long ucPatientId, Long patientProfileId);


    /**
     * 扫码、短信认领处方
     * @param req
     */
    Result<Void> patientReceivePrescription(PatientCommonHandleReq req);

    /**
     * 用药建议——患者完善信息更新处方信息
     *
     * @param revisitRemindInfoAndPatientInfoDTO
     * @return
     */
    void updateDataForPatientImproveInformation(RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO);

    Map<String, Integer> queryUnionPrescriptionInnerType(Set<String> parentSnList);

    Integer getDoctorRecomCount(BdAccompanyQueryReq req);

    PrescriptionSimpleInstanceBO getNewestInstance(Long ucPatientId);

    void preSaveReserveInfoForAdvice(String parentSn);

    MsgVO sendWesternPreInstanceInReviewImMsg(MedicationRecom recom, DrMedicationRecomInfo recomInfo);

    String queryLastTreatmentPlanAssociatedCombination(Long ucDoctorId, Long ucPatientId, List<DiagnosisVO> diagnosisVOList, Long patientProfileId);

    Boolean checkExistByTreatment(Long ucDoctorId, Long ucPatientId);

    /**
     * 查询中药处方用药周期小于等于三天的数据
     *
     * @return
     */
    List<XuFangRemindBacklogDTO> queryMedicationPeriodLessThanThreeDays(String param);

    /**
     * 处理关联表的子处方和父处方的状态
     *
     * @author liuqiuyi
     * @date 2025/8/11 16:13
     */
    List<String> updateStateByRecommendParam(RecommendStateRequest recommendStateRequest);

    Long profileIdByInstanceSn(String instanceSn);
}
