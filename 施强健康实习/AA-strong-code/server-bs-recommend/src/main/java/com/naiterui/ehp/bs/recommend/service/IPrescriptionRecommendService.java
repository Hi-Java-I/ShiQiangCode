package com.naiterui.ehp.bs.recommend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageRequestDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedDetailVO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecommendedVO;
import com.drstrong.health.common.request.QueryrPrescriptionListReq;
import com.drstrong.health.common.vo.prescription.PrescriptionRecomVO;
import com.drstrong.health.common.vo.recom.QueryEffectiveRecommendVO;
import com.drstrong.health.common.vo.team.DoctorTeamRecommendResponse;
import com.drstrong.health.order.model.old.prescription.MallPrescriptionDTO;
import com.drstrong.health.order.model.request.recommend.RecommendStateRequest;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionRecomDetail;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionBusinessRelation;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionRecomEntity;
import com.naiterui.ehp.bs.recommend.bo.MatchRecommendSkuBO;
import com.naiterui.ehp.bs.recommend.dto.prescription.*;
import com.naiterui.ehp.bs.recommend.vo.*;
import com.naiterui.ehp.bs.recommend.vo.prescription.DrPrescriptionRecommendVO;
import com.naiterui.ehp.bs.recommend.vo.recom.SkuAmountVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.MedicationRecommendDTO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendPageQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.PrescriptionRecommendSumQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 处方推荐Service
 */
public interface IPrescriptionRecommendService extends IService<PrescriptionRecomEntity> {
    /**
     * 西药处方汇总
     */
    PrescriptionRecommendSumVO westernSumList(PrescriptionRecommendSumQueryVO queryVO);

    void fillEffectivenessForRecommendPrescriptionVO(List<RecommendPrescriptionVO> recommendPrescriptions);

    PrescriptionRecommendSumVO westernSumListPatientMerge(PrescriptionRecommendSumQueryVO queryVO) throws BusinessException;

    List<RecommendPrescriptionVO> generateRecommentPrescriptions(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId, Integer pageStart, Integer pageSize, boolean sort);

    List<RecommendPrescriptionVO> generateRecommentPrescriptionsV3(List<RecommendPrescriptionVO> recommendPrescriptions, Integer agencyId, DoctorVO doctorVO);

    /**
     * 西药推荐处方、历史处方、常用处方分页
     */
    PageVO<PrescriptionVO> westernPageList(PrescriptionRecommendPageQueryVO queryVO);

    PageVO<PrescriptionVO> westernPageListPatientMerge(PrescriptionRecommendPageQueryVO queryVO) throws BusinessException;

    /**
     * 西药推荐处方、历史处方、常用处方详情
     */
    RecommendPrescriptionDetailVO westernDetail(Long id, Integer type, Long doctorId, Long patientId);

    /**
     * 中药处方汇总
     */
    ChinesePrescriptionSumVO chineseSumList(PrescriptionRecommendSumQueryVO queryVO);

    ChinesePrescriptionSumVO chineseSumListPatientMerge(PrescriptionRecommendSumQueryVO queryVO) throws BusinessException;

    /**
     * 中药推荐处方、历史处方、常用处方分页
     */
    PageVO<ChineseHistoryPrescriptionVO> chinesePageList(PrescriptionRecommendPageQueryVO queryVO);

    PageVO<ChineseHistoryPrescriptionVO> chinesePageListPatientMerge(PrescriptionRecommendPageQueryVO queryVO) throws BusinessException;

    /**
     * 中药推荐处方、历史处方、常用处方详情
     */
    ChinesePrescriptionDetailVO chineseDetail(Long id, Integer type, Long doctorId, Long patientId);

    /**
     * 智能药品推荐
     *
     * @param medicationRecommendDTO
     */
    List<MedicationSkuVO> intelligentRecommend(MedicationRecommendDTO medicationRecommendDTO);

    /**
     * 查询所有有效的skuIds 根据agencyId
     *
     * @param agencyId
     * @return
     */
    List<Long> getAllEffectiveSkuIdsByAgencyId(Integer agencyId);

    /**
     * 查询库存
     *
     * @param skuIds
     * @return
     */
    List<SkuAmountVO> getAllSkuAmount(Set<Long> skuIds);

    /**
     * @param prescriptionType 处方类型:1西药处方，2中药处方，3线下处方
     * @param ucPatientId      患者id
     * @param ucDoctorId       医生id
     * @author liuqiuyi
     * @date 2022/6/16 19:24
     */
    MedicationPlanVO medicationPlan(Integer prescriptionType, Long ucPatientId, Long ucDoctorId, Long patientProfileId);


    /**
     * 健康商城获取处方信息
     *
     * @param ids
     * @return
     */
    List<MallPrescriptionDTO> getChinesePrescriptionByIds(Set<Long> ids);


    List<MallPrescriptionDTO> getWesternPrescriptionByIds(Set<Long> ids);


    /**
     * 健康商城 中西药处方状态更新统一处理
     *
     * @param ids
     * @param status
     */
    @Deprecated
    void updatePrescription(Set<Long> ids, Integer status);

    /**
     * @return RecommendPrescriptionVO
     * @title 复诊预约优化二期
     * @description 查询出推荐权重值最大的西药推荐处方
     * @author liping
     * @create 2023/9/9
     * @version 1.0
     * @param[1] queryVO
     */
    RecommendPrescriptionVO getSuggestWestern(PrescriptionRecommendSumQueryVO queryVO);


    List<RecommendPrescriptionVO> getSuggestWesternList(PrescriptionRecommendSumQueryVO queryVO, boolean isMainDiagnosis);

    List<RecommendPrescriptionVO> getSuggestWesternLisV2(PrescriptionRecommendSumQueryVO queryVO, boolean isMainDiagnosis);

    DiagnosticDrugsVO diagnosticDrugsCategory(DiagnosticDrugsCategoryRequest diagnosisList);

    String fillCompletedCourse(List<RecommendPrescriptionVO> voList, Long patientId);

    String fillCompletedCourseV2(List<RecommendPrescriptionVO> voList, Long patientId);

    PageResult<RecommendPrescriptionVO> getSuggestWesternServiceRecord(PageRequestDTO pageParamVO, Long recommendId, Long patient);

    PageResult<RecommendPrescriptionVO> getSuggestWesternServiceRecordV2(PageRequestDTO paramVo, String prescriptionSn, Long patientId);

    void fillDoctorUseNum(List<RecommendPrescriptionVO> recommendPrescriptions);

    List<PrescriptionRecom> selectListIdList(List<Long> idList);

    List<PrescriptionRecomDetail> getDetailsByRecomId(Long recomId);

    List<PrescriptionRecommendedVO> recommendedList(QueryrPrescriptionListReq queryrPrescriptionListReq);

    void addDoctorPrescriptionRecom(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO);

    void updateDoctorPrescriptionRecom(DrPrescriptionRecommendDTO drPrescriptionRecommendDTO);

    DrPrescriptionRecommendVO doctorPrescriptionRecomDetail(Long prescriptionRecommendId);

    PageVO<DrPrescriptionRecommendVO> doctorPrescriptionRecomList(DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);

    void deleteDoctorPrescriptionRecom(DrPrescriptionRecommendDeleteDTO drPrescriptionRecommendDeleteDTO);

    void removeByPrescriptionRecomId(Long drPrescriptionRecommendId, Date now, String changedBy);

    void updateAuditStatusByPrescriptionSn(String prescriptionSn, Integer auditStatus, String changedBy);

    Map<Long, BigDecimal> getPrescriptionPriceByPreIds(List<Long> preIds);

    List<RecommendPrescriptionVO> selectNewRecomRecommendPrescriptionVO(PrescriptionRecommendSumQueryVO queryVO);

    PrescriptionRecomVO getPrescriptionRecomById(Long prescriptionRecomId);

    Integer cmsUsageJsonInit(UsageJsonInit usageJsonInit);

    List<RecommendPrescriptionVO> getPrescriptionRecommendedByPrescriptionSns(List<String> prescriptionSns);

    void checkUsePrescription(String prescriptionSn);

    PrescriptionRecommendedDetailVO recommendedPrescriptionDetail(String prescriptionSn, Long patientId, PrescriptionBusinessRelation.UsageDosage usageDosage);

    /**
     * 批量获取推荐处方详情List
     *
     * @param prescriptionSnList
     * @return
     */
    List<PrescriptionRecommendedDetailVO> recommendedPrescriptionDetailList(List<String> prescriptionSnList);

    /**
     * 全匹配查询(种类、数量都一致)
     *
     * @param matchRecommendSkus
     * @return
     */
    List<RecommendPrescriptionVO> getAllMatchPrescriptionRecommendBySku(List<MatchRecommendSkuBO> matchRecommendSkus);


    /**
     * 种类匹配查询
     *
     * @param matchRecommendSkus
     * @return
     */
    List<RecommendPrescriptionVO> getMatchPrescriptionRecommendByDrugType(List<MatchRecommendSkuBO> matchRecommendSkus, Long doctorId);

    List<MedicationRecomVO> medicationRecomByInstanceSnList(Set<String> allInstanceSn, ListRecommendByParamDTO listRecommendByParamDTO);

    List<ApplicationRecordVO> medicationRecomList(Set<String> allInstanceSn);
    List<ApplicationRecordVO> listMedicationRecomByInstanceSn(String allInstanceSn);


    List<MedicationRecomVO> unitedHealthRecomByInstanceSnList(Set<String> allInstanceSn, ListRecommendByParamDTO listRecommendByParamDTO);

    List<PrescriptionRecomEntity> selectListByPrescriptionSns(List<String> prescriptionSn);

    List<MedicationRecomDetail> listSkuName(Set<Long> recommendIds);

    String transPlatformToDoctor(TransPlatformToDoctorInit transPlatformToDoctorInit);

    List<PrescriptionRecommendedDetailVO> getRecommendedPrice(List<String> prescriptionSn);

    PageVO<com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO> doctorPrescriptionRecomListV2(com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO, Integer source);

    PageVO<com.drstrong.health.common.vo.prescription.DrPrescriptionRecommendVO> singlePrescriptionRecomList(com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);

    PageVO<DrPrescriptionRecommendVO> platformPrescriptionRecomList(DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);

    PrescriptionRecommendedDetailVO queryRecommendPrescriptionDetailBySn(String prescriptionSn);

    List<DoctorTeamRecommendResponse> parentPrescriptionRecomList(List<String> parentSnList);

    /**
     * 处方状态变更，包括父处方状态变更
     *
     * @author liuqiuyi
     * @date 2025/8/11 15:09
     */
    List<String> updateRecommendStatus(RecommendStateRequest recommendStateRequest);

    /**
     * 获取有效的父处方
     *
     * @author liuqiuyi
     * @date 2025/8/21 20:51
     */
    List<QueryEffectiveRecommendVO> queryRecommendBaseInfoByParentSn(ListRecommendByParamDTO listRecommendByParamDTO);

    /**
     * 更新待审核处方信息
     *
     * @author liuqiuyi
     * @date 2025/8/23 14:37
     */
    void updateWaitAuditRecommendMsgInfo(List<String> parentSnList, RecommendStateRequest recommendStateRequest);

    /**
     * 更新待审核处方作废信息
     *
     * @author liuqiuyi
     * @date 2025/8/23 14:37
     */
    void updateWaitAuditRecommendMsgInfo(String parentSn, Integer invalid);
}
