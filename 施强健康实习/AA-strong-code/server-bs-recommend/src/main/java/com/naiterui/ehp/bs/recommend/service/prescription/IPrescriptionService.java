package com.naiterui.ehp.bs.recommend.service.prescription;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.prescription.ProtocolPrescriptionDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryHabitualMedicationReq;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.request.prescription.*;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.drstrong.health.common.response.prescription.AgreementPrescriptionResponse;
import com.drstrong.health.common.response.prescription.BatchOperationPrescriptionResponse;
import com.drstrong.health.common.response.prescription.MallPrescriptionResponse;
import com.drstrong.health.common.response.prescription.RpMatchResultResponse;
import com.drstrong.health.common.vo.EfficacyFollowupBacklogVO;
import com.drstrong.health.common.vo.PrescriptionUnpaidBacklogVO;
import com.drstrong.health.common.vo.UniteStatusVO;
import com.drstrong.health.common.vo.XufangRemindBacklogVO;
import com.drstrong.health.common.vo.cure.RecentPrescriptionRequireCheckVO;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ImportChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.order.model.response.order.AgreementDeliveryInfoVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionEntity;
import com.naiterui.ehp.bs.recommend.dto.DealCategoryDTO;
import com.naiterui.ehp.bs.recommend.vo.ApplicationRecordVO;
import com.naiterui.ehp.bs.recommend.vo.PatientInfoAndRevisitInfo;
import com.naiterui.ehp.bs.recommend.vo.PrescriptionSimpleInfo;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.RecommendPrescriptionVO;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * <p>
 * 处方主表 服务类
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-12
 */
public interface IPrescriptionService extends IService<PrescriptionEntity> {

    PrescriptionVO queryPrescriptionDetailInfo(String prescriptionSn, Boolean querySnapshotFlag);


    /**
     * 保存、修改协定方
     *
     * @param dto
     * @return
     */
    String saveOrUpdateProtocolPrescription(ProtocolPrescriptionDTO dto);

    /**
     * 保存协定方
     *
     * @param dto
     */
    PrescriptionEntity saveProtocolPrescription(ProtocolPrescriptionDTO dto);

    /**
     * 修改协定方
     *
     * @param dto
     */
    PrescriptionEntity buildUpdatePrescriptionEntity(ProtocolPrescriptionDTO dto);

    /**
     * 查询处方
     *
     * @param prescriptionSn
     * @return
     */
    PrescriptionEntity queryByPrescriptionSn(String prescriptionSn);


    /**
     * 删除处方
     *
     * @param dto
     * @return
     */
    void delByPrescriptionSn(ProtocolPrescriptionDTO dto);


    /**
     * 查询处方列表
     *
     * @param request
     * @return
     */
    PageResult<PrescriptionVO> queryPage(QueryPrescriptionRequest request);


    List<PrescriptionEntity> selectBySnList(Collection<String> snCollection);

    /**
     * 通过sku上下架状态修改处方有效、无效状态
     */
    void updateEfficientStatusBySku(String prescriptionSn);

    Map<String, AgreementDeliveryInfoVO> getAgreementDeliveryInfo(Set<String> prescriptionSnList);

    Map<String, AgreementDeliveryInfoVO> getOnlyDeliveryMsg(Set<String> prescriptionSnList);

    List<PrescriptionSimpleVO> queryProtocolPrescriptionList(QueryPrescriptionRequest request);

    /**
     * 医生端-协定方列表分页查询
     *
     * @param request
     * @return
     */
    PageResult<PrescriptionSimpleVO> queryProtocolPrescriptionPage(QueryPrescriptionRequest request);


    /**
     * 推荐处方、协定方查询
     *
     * @param queryVO
     * @return
     */
    List<RecommendPrescriptionVO> recommendPrescriptionList(PrescriptionRecommendSumQueryVO queryVO);

    /**
     * 推荐处方、协定方查询  全新排序规则
     *
     * @param queryVO
     * @return
     */
    List<RecommendPrescriptionVO> recommendPrescriptionListNew(PrescriptionRecommendSumQueryVO queryVO);

    /**
     * 协定方详情
     *
     * @param request
     */
    PrescriptionVO prescriptionDetailInfo(QueryPrescriptionRequest request);


    /**
     * 获取推荐处方关联的协定方
     * 传推荐处方编码
     *
     * @param prescriptionSnSet
     * @return
     */
    Map<String, List<PrescriptionSimpleVO>> queryPrescriptionRelation(Set<String> prescriptionSnSet);


    /**
     * 导出中药处方逻辑处理
     * 协定方、历史处方、常用方统一结构
     *
     * @param request
     * @return
     */
    ImportChinesePrescriptionInfoVO importChinesePrescriptionInfo(ImportPrescriptionRequest request);


    /**
     * 处方药品明细
     *
     * @param prescriptionSn
     * @return
     */
    List<PrescriptionSkuVO> getPrescriptionSkuVO(String prescriptionSn);


    /**
     * 增加处方使用次数
     *
     * @param prescriptionSn
     */
    void addPrescriptionFrequency(String prescriptionSn);

    /**
     * 处方模板使用校验
     *
     * @param prescriptionSn
     */
    void checkUsePrescription(String prescriptionSn);


    /**
     * 协定方数量
     * @param request
     * @return
     */
    Integer queryPrescriptionCount(QueryPrescriptionRequest request);


    /**
     * 修改处方方使用状态
     *
     * @param dto
     */
    void updateUseStateByPrescriptionSn(ProtocolPrescriptionDTO dto);

    /**
     * 修改处方方使用状态 之前  校验
     *
     * @param dto
     */
    ProtocolPrescriptionCheckVO checkBeforeUpdateUseStateByPrescriptionSn(ProtocolPrescriptionDTO dto);

    /**
     * 修改处方来源人ucId
     *
     * @param dto
     */
    void updateSourceUcIdByPrescriptionSn(ProtocolPrescriptionDTO dto);



    List<AgreementPrescriptionResponse> queryByAgreementRequest(QueryAgreementRequest queryAgreementRequest);

    void association(String prescriptionSn, String associationId);

    String updateZbProductCode(MultipartFile file) throws IOException, InvalidFormatException;

    /**
     * 批量查询协定方名称
     *
     * @param prescriptionSnList
     * @return
     */
    Map<String, String> batchQueryXdfName(List<String> prescriptionSnList);

    Boolean checkAgreementName(String name);

    void prescriptionLeTaoMsgPushJob();

    List<AgreementIngredientInfoVO> getAgreementIngredientInfo(String prescriptionSn);

    Map<String, List<AgreementIngredientInfoVO>> getAgreementIngredientInfoByMap(List<String> prescriptionSnList, Long ucDoctorId, Integer currentRoleId);

    PrescriptionDeliveryInfoVO getPrescriptionDeliveryInfoVO(String prescriptionSn, String serialNumber);

    /**
     * 保存/修改联合用药
     *
     * @param req
     */
    UnionDrugOperationResultVO saveOrUpdateUnionUseDrug(UnionUseDrugReq req);

    /**
     * 联合用药详情
     *
     * @param prescriptionSn
     */
    List<PrescriptionUnionDrugVO> getUnionUseDrugDetail(String prescriptionSn);

    /**
     * 批量解除联合用药
     *
     * @param prescriptionSns
     */
    void batchDelUnionUseDrug(List<String> prescriptionSns);

    List<PrescriptionRecommendedVO> recommendedList(QueryrPrescriptionListReq queryrPrescriptionListReq, Boolean getRelationFlag);

    /**
     * 批量修改处方使用状态
     *
     * @param request
     * @return
     */
    BatchOperationPrescriptionResponse batchUpdateUseState(BatchOperationPrescriptionRequest request) throws BusinessException;

    List<RecommendPrescriptionVO> recommendPrescriptionListImportNew(PrescriptionRecommendSumQueryVO queryVO);

    List<RecommendPrescriptionVO> recommendPrescriptionListV2(PrescriptionRecommendSumQueryVO queryVO);

    PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(String prescriptionSn, Boolean queryUniteMedicineFlag, Long ucDoctorId, Long associatedId);

    /**
     * 药品匹配推荐
     */
    RpMatchResultResponse drugMatchRecommend(RpMatchRecommendRequest rpMatchRecommendRequest);

    UnitePrescriptionDetailVO uniteMedicationDetail(String prescriptionSn, Integer recommendType, Long instanceId);

    ApplicationRecordVO mapToApplicationRecordVO(UnitePrescriptionDetailVO vo);

    /**
     * 查看联合处方详情,如果是新的联合处方数据,传prescriptionSn,历史处方数据传recommendType和instanceId
     *
     * @author liuqiuyi
     * @date 2024/9/5 14:47
     */
    UnitePrescriptionDetailVO unitePrescriptionDetail(String prescriptionSn, Integer recommendType, Long instanceId);

    MallPrescriptionResponse getPrescriptionDetailInfo(List<MallPrescriptionReq> mallPrescriptionReqList, boolean checkUnitePrescription);

    List<PrescriptionRecommendedVO> joinRecommendPrescriptionList(PrescriptionRecommendedReq recommendedReq);

    List<PrescriptionVO> queryPrescriptionInfoByPrescriptionSns(List<String> prescriptionSns);

    Map<String, String> batchQueryXdfImage(List<String> prescriptionSnList);

    PageResult<QueryPagePrescriptionVO> pageQuery(QueryPrescriptionReq request);

    PageResult<QueryPagePrescriptionVO> pageQueryV2(QueryPrescriptionReq request);

    PageResult<QueryPagePrescriptionVO> simpleAggPageQuery(QueryPrescriptionReq request);

    List<ProtocolPrescriptionVO> queryAgreementForHabitualMedication(QueryHabitualMedicationReq queryHabitualMedicationReq);

    List<ProtocolPrescriptionVO> selectListBySnLikeKey(List<String> skuCodeList, Integer agencyId, String keyStr);

    Boolean isExistBySn(String prescriptionSn);

    Map<Long,List<Long>> dealCategory(DealCategoryDTO dto);

    List<PrescriptionUnionDrugVO> getUnionUseDrugDetailV2(Long unionUseDrugId);

    List<PrescriptionVO> doctorPrescriptionList(long ucDoctorId);

    DaPrescriptionDetailVO doctorPrescriptionDetail(long ucDoctorId);

    Map<String, PrescriptionVO> queryPrescriptionInfoMap(List<String> prescriptionSns);

    Map<String, PrescriptionVO> queryAgreementPrescriptionVOMap(List<String> prescriptionSnList);

    Boolean checkAutomaticGenerateCombination(String prescriptionSn, Long operatorUcId, String operatorName);

    MallPrescriptionResponse getTreatmentPlanInfo(List<MallPrescriptionReq> mallPrescriptionReqList, Long ucDoctorId);

    Map<String, Long> queryPrescriptionPriceBySns(Set<String> prescriptionSns);

    List<PrescriptionEntity> vagueQueryPrescriptionByKeyStr(String searchKey);

    PatientInfoAndRevisitInfo getPatientInfoAndRevisitInfo(String prescriptionSn);

    Result<UniteStatusVO> unitePrescriptionDetailCheck(String prescriptionSn, Integer source, Long ucUserId);

    List<PrescriptionSimpleInfo> getRecentPrescriptionInfo(Long doctorUcId, Long patientUcId);

    PrescriptionSimpleInfo getRecentOnePrescriptionInfo(Long doctorUcId, Long patientUcId);

    RecentPrescriptionRequireCheckVO checkRecentPrescriptionRequireFlag(Long doctorUcId, Long patientUcId);

    LastPatientInfoVo recommendLastPatientInfo(Long ucDoctorId, Long ucPatientId);

    UnitePrescriptionDetailVO unitePrescriptionServiceFee(String prescriptionSn);

    void repairUnpaidBacklogInfo(Long ucUserId, List<String> parentSnList);

    List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> getUnitePrescriptionDetail(List<String> prescriptionSnList);

    List<XufangRemindBacklogVO> getXufangRemindPrescriptionInfo(List<String> prescriptionSnList);

    List<EfficacyFollowupBacklogVO> getEfficacyFollowupPrescriptionInfo(List<String> serialNumberList);

    PageResult<PatientPrescriptionVO> getPatientPrescriptionInfo(Long doctorUcId, Integer pageNo, Integer pageSize, Long patientUcId);

    PageResult<PatientPrescriptionVO> getPatientPrescriptionInfoV2(Long doctorUcId, String patientProfileSearchKey, Integer pageNo, Integer pageSize, Long patientUcId);

    DoctorPrescriptionRecordQuantityVO getDoctorPrescriptionRecordQuantity(DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws ParseException;

    PageResult<DoctorPrescriptionRecordInfoVO> pageQueryDoctorPrescriptionRecord(DoctorPrescriptionRecordReq doctorPrescriptionRecordReq) throws ParseException;

    Boolean verifyPhoneFormat(String phone);
}
