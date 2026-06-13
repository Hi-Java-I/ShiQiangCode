package com.naiterui.ehp.bs.recommend.mapper.prescription;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.request.bd.BdAccompanyQueryReq;
import com.drstrong.health.common.request.prescription.PrescriptionInstanceRequest;
import com.drstrong.health.common.response.prescription.ParentPreInstanceRelationResponse;
import com.drstrong.health.common.vo.prescription.HistoryPrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.naiterui.ehp.bp.bo.recommend.param.ListRecommendByParamDTO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.controller.request.ImportPrescriptionRequest;
import com.naiterui.ehp.bs.recommend.controller.response.PrescriptionParentInfoResponse;
import com.naiterui.ehp.bs.recommend.dto.XuFangRemindBacklogDTO;
import com.naiterui.ehp.bs.recommend.vo.PrescriptionSimpleInfo;
import com.naiterui.ehp.bs.recommend.vo.SyncRequest;
import com.naiterui.ehp.bs.recommend.vo.UnitePrescriptionVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.PrescriptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 处方实例关联表 Mapper 接口
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-12-21
 */
@Mapper
public interface PrescriptionInstanceRelationMapper extends BaseMapper<PrescriptionInstanceRelation> {

    List<String> getPrescriptionSnsByInstanceId(Long instanceId);

    PrescriptionParentInfoResponse findLatestRecomParentByUcIds(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);
    PrescriptionParentInfoResponse findLatestHealthParentByUcIds(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    /**
     * 处方实例相关信息查询
     *
     * @param instanceId
     * @return
     */
    PrescriptionInstanceInfoVO queryInstanceInfo(Long instanceId);

    List<PrescriptionInstanceInfoVO> listInstanceInfo(@Param("instanceIds") List<Long> instanceIds);


    IPage<PrescriptionVO> selectByImportPrescriptionRequest(@Param("request") ImportPrescriptionRequest request, IPage<PrescriptionVO> page);

    /**
     * 【阳光化收入结算】临时处理兼容性使用，后面不再使用
     *
     * @param parentSn
     * @return
     */
    @Deprecated
    PrescriptionVO selectHistoryPrescriptionInfoByParentSn(@Param("parentSn") String parentSn);

    /**
     * 修改发送状态
     *
     * @param instanceId
     */
    void updateSendStateByInstanceId(Long instanceId);

    /**
     * 通过实例id查询父实例
     *
     * @param instanceId
     * @return
     */
    @Deprecated
    PrescriptionInstanceRelation queryParentInstanceByInstanceId(Long instanceId);

    /**
     * 通过实例编号查询父实例
     *
     * @param instanceSn
     * @return
     */
    PrescriptionInstanceRelation queryParentInstanceByInstanceSn(String instanceSn);


    /**
     * 查询联合处方子实例售后状态
     *
     * @param parentSn
     * @return
     */
    Set<Integer> queryMedicationRecomRefundStatus(String parentSn);

    /**
     * 查询联合处方子实例购买状态
     *
     * @param parentSn
     * @return
     */
    Set<Integer> queryMedicationRecomBuyStatus(String parentSn);


    /**
     * 获取未同步的历史处方数据
     *
     * @return
     */
    Integer getRecommendHistoryCount(@Param("request") SyncRequest request);


    /**
     * 获取未同步的历史处方数据
     *
     * @return
     */
    Page<MedicationRecom> getRecommendHistor(@Param("request") SyncRequest request, Page<MedicationRecom> medicationRecomPage);


    // 自定义的批量插入方法
    int batchInsert(@Param("list") List<PrescriptionInstanceRelation> list);

    /**
     * 查询有效协定方实例
     *
     * @param prescriptionSn
     * @return
     */
    List<MedicationRecom> queryEffectiveXdfInstance(@Param("prescriptionSn") String prescriptionSn, @Param("ids") Set<Long> instanceIds);


    IPage<UnifiedPrescriptionInstanceInfoVO> getPatientPreInstancePageList(IPage<UnifiedPrescriptionInstanceInfoVO> page, @Param("request") PrescriptionInstanceRequest request);

    List<String> listParentInstanceRelation(@Param("listRecommendByParamDTO") ListRecommendByParamDTO listRecommendByParamDTO);

    IPage<UnitePrescriptionVO> pageQueryUnitePrescription(@Param("ucPatientId") Long ucPatientId, IPage<PrescriptionVO> page);

    /**
     * 历史处方列表
     */
    IPage<HistoryPrescriptionInfoVO> selectHistoryPrePage(@Param("request") ImportPrescriptionRequest request, IPage<HistoryPrescriptionInfoVO> page);

    IPage<HistoryPrescriptionInfoVO> selectParentPage(@Param("request") ImportPrescriptionRequest request, IPage<HistoryPrescriptionInfoVO> page);
    List<Long> selectParentIds(@Param("request") ImportPrescriptionRequest request);

    /**
     * 联合处方子实例
     *
     * @param parentIds
     * @return
     */
    List<HistoryPrescriptionInfoVO> selectPreInstanceByParenIds(@Param("parentIds") List<Long> parentIds);

    List<ParentPreInstanceRelationResponse> queryParentPrescriptionInstance(@Param("request") PrescriptionInstanceRequest request);

    /**
     * 通过编号查询所有子处方
     *
     * @param instanceSn
     * @return
     */
    List<PrescriptionInstanceRelation> queryAllChildInstanceByInstanceSn(String instanceSn);

    Integer getDoctorRecomCount(@Param("req") BdAccompanyQueryReq req);

    /**
     * 查询六个月内，这对医患关系，在当前诊断下开的最近一次的关联推荐方的治疗方案
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @param diagnosisIdList
     * @param chineseDiagnosisIdList
     * @param patientProfileId
     * @return
     */
    String queryLastTreatmentPlanAssociatedCombination(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId,
                                                       @Param("diagnosisIdList") List<Long> diagnosisIdList, @Param("chineseDiagnosisIdList") List<Long> chineseDiagnosisIdList,
                                                       @Param("patientProfileId") Long patientProfileId);

    /**
     * 校验治疗方案是否存在（不包含健康辅助方）
     *
     * @param ucDoctorId
     * @param ucPatientId
     * @return
     */
    Boolean checkExistByTreatment(@Param("ucDoctorId") Long ucDoctorId, @Param("ucPatientId") Long ucPatientId);

    List<XuFangRemindBacklogDTO> queryMedicationPeriodLessThanThreeDays(@Param("ucUserId") String ucUserId);

    List<String> getWaitBuyParentSnByUcPatientIdIdAndUcDoctorId(@Param("ucPatientId") Long ucPatientId, @Param("ucDoctorId") Long ucDoctorId);
}
