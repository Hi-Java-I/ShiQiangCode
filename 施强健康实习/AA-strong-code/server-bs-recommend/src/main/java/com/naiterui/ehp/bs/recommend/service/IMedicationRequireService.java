package com.naiterui.ehp.bs.recommend.service;

import cn.hutool.core.lang.Pair;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.MedicationRequireDetailReq;
import com.drstrong.health.common.request.RequireFeeRequest;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import com.drstrong.health.common.request.prescription.PrescriptionRequireReq;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.vo.prescription.ImportHistoryPreInfoVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequireDetail;
import com.naiterui.ehp.bs.recommend.bean.prescription.PrescriptionInstanceRelation;
import com.naiterui.ehp.bs.recommend.controller.v2.vo.MedicationRequireExpireVO;
import com.naiterui.ehp.bs.recommend.dto.MedicationRequireInfoDTO;
import com.naiterui.ehp.bs.recommend.dto.RequireMedicineStockDTO;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireDetailVO;
import com.naiterui.ehp.bs.recommend.vo.require.DrRequireVO;
import com.naiterui.ehp.bs.recommend.vo.require.InMedicationRequireVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IMedicationRequireService {

    /**
     * 医生端求药列表
     * @return
     * @throws BusinessException
     */
    PageVO<DrRequireVO> getDrRequireList(Long doctorId, Integer status, PageParamVO pageParamVO) throws BusinessException;

    /**
     * 暂停用药
     * @param requireId
     * @param doctorId
     * @throws BusinessException
     */
    void requireSuspend(Long requireId, String remark, Long doctorId) throws BusinessException;

    /**
     * 处理求药申请
     * @param requireId
     * @throws BusinessException
     */
    MedicationRequire handleRequire(Long requireId, Integer status, String remark) throws BusinessException;


    /**
     * 处理求药申请
     * @param requireId
     * @throws BusinessException
     */
    MedicationRequire handleRequireV2(Long requireId, Integer status, Boolean isAutoRequire, String newInstanceSn) throws BusinessException;

    /**
     * 药方失效后再次求药
     * IMedicationRequireService.addAgainRequire()
     *
     * @param patientId
     * @param recommendId
     *
     * @return
     *
     * @throws BusinessException
     * @since 1.0.0
     */
    void addAgainRequire(Long patientId, Long recommendId) throws BusinessException;

    /**
     * 获取求药记录
     * @param requireId
     * @return
     * @throws BusinessException
     */
    MedicationRequire get(Long requireId) throws BusinessException;

    /**
     * 患者再次求药申请
     */
    void addAgainRequireRecom(Long patientId, Long recommendId) throws BusinessException;

    /**
     * 医生处理患者续方申请时，查看上一次的处方信息
     *
     * @param requireId 续方申请id
     * @return {@link Result}<{@link DrRequireDetailVO}>
     */
    Result<DrRequireDetailVO> getPreRecommendInfoByRequireId(Long requireId);

    /**
     * 迁移未处理的续方申请到续方待办
     *
     * @return {@link Result}<{@link Void}>
     */
    Result<Void> initXufangBacklogData();

    /**
     * 根据处方id获取续方申请相关文案信息
     *
     * @param recommendId 处方id
     * @return {@link MedicationRequireInfoDTO}
     */
    MedicationRequireInfoDTO getMedicationRequireInfoDTOByRecommendId(Long recommendId);

    List<MedicationRequireInfoDTO> listMedicationRequireInfoByIdOrSnList(Set<Long> recommendIds, Set<String> parentInstanceSnList);

    List<InMedicationRequireVO> getMedicationRequireByDoctorIdList(List<Long> ucDoctorIdList);

    List<InMedicationRequireVO> getMedicationRequireListByDoctorIdList(List<Long> ucDoctorIdList);

    Result<MedicationRequireExpireVO> checkBeforeDoctorProcessMedicationRequire(Long requireId);

    /**
     * 变更求药状态
     */
    void updateMedicationRequireApplyStatus(Long requireId,Integer applyStatus);


    List<MedicationRequireDTO> selectMedicationRequireDTOByWorkOrderPerformanceRequest(WorkOrderPerformanceRequest request);


    Pair<Integer, List<MedicationRequire>> pageMedicationRequireByParentInstanceSnList(String parentInstanceSn, int start, int num);

    /**
     * 根据患者id集合获取昨天的续方申请单
     * @param patientIds
     * @return
     */
    List<MedicationRequireBO> getYesterdayMedicationRequires(Set<Long> patientIds);

    List<InMedicationRequireVO> getMedicationRequireListByIdList(List<Long> idList);

    List<MedicationRequireDTO> listRequireByIds(List<Long> idList);

    MedicationRecommendDTO getRecomDTOById(Long recomId);


    void saveApplyRequireRecom(PrescriptionRequireReq requireReq) throws BusinessException;

    Long saveApplyRequireRecomV2(PrescriptionRequireReq requireReq) throws Exception;

    UnitePrescriptionDetailVO getPreRecomInfo(Long requireId);

    Boolean hasInstanceSnToday(String instanceSn);

    void xfStartCreateUniteRecom(MedicationRequire againRequire,
                                 ImportHistoryPreInfoVO importHistoryPreInfoVO,
                                 List<PrescriptionInstanceRelation> prescriptionInstanceRelations,
                                 List<MedicationRequireDetail> details,
                                 DoctorVO doctorVO,
                                 Integer agencyId,
                                 Boolean isSingleHealth);

    void xfStartCreateChineseRecom(MedicationRequire againRequire,
                                   ImportHistoryPreInfoVO importHistoryPreInfoVO,
                                   List<PrescriptionInstanceRelation> prescriptionInstanceRelations,
                                   Integer agencyId);

    void updateMedicationRequireApplySubStatus(Long requireId, Integer applySubStatus, String parentInstanceSn);

    UnitePrescriptionDetailVO getMedicationRequireDetail(MedicationRequireDetailReq req);

    Map<String, Boolean> checkHasInProgressRequire(List<String> parentSn);

    List<RequireMedicineStockDTO> getChineseStockNotEnoughListV2(List<RequireMedicineStockDTO> result, Integer agencyId);

    List<RequireMedicineStockDTO> checkProductStatus(List<MedicationRequireDetail> details, DoctorVO doctorVO, Integer agencyId, List<PrescriptionInstanceRelation> prescriptionInstanceRelations);

    List<RequireMedicineStockDTO> checkProductStatusV2(List<RequireMedicineStockDTO> result, Integer agencyId);

    List<RequireMedicineStockDTO> dealQueryAgreementStock(List<MedicationRequireDetail> details, DoctorVO doctorVO, Integer agencyId, List<PrescriptionInstanceRelation> prescriptionInstanceRelations);

    List<RequireMedicineStockDTO> dealQueryAgreementStockV2(List<RequireMedicineStockDTO> result, Integer agencyId);

    List<RequireMedicineStockDTO> getRequireMedicineStockDTOS(List<RequireMedicineStockDTO> result);

    void exportStockNotEnough(String date,HttpServletRequest request, HttpServletResponse response);

    List<RequireMedicineStockDTO> getRedisStockNotEnoughList(String date);

    TreatmentServiceFeeSettingLogResponse getFee(RequireFeeRequest request);

    boolean hasUnPayRequire(String parentSn);

    Map<Long, Boolean> requireFailCheck(List<MedicationRequire> requireList);

    void updateAutoRequireStatus(Long requireId, Integer applyStatus, Integer applySubStatus, String newParentInstanceSn);

    void updateFailRequire(Long requireId, String remark);

    /**
     * 获取患者未发起续方的数据
     *
     * @return
     */
    List<String> getNoRequireMedication(List<String> parentInstanceSnList);

    MedicationRequire getOriginRequire(String parentInstanceSn);

    MedicationRequire createMedicationRequire(PrescriptionInstanceRelation parentInstanceRelation, Long patientId, Long extId);
}
