package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.prescription.DrPrescriptionRecommendListDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryHabitualMedicationReq;
import com.drstrong.health.common.request.prescription.PrescriptionRecommendedReq;
import com.drstrong.health.common.request.prescription.QueryPrescriptionReq;
import com.drstrong.health.common.vo.prescription.*;
import com.drstrong.health.common.vo.recom.ChineseCustomPrescriptionSubVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.recom.HotRecomInfoVO;
import com.drstrong.health.common.vo.recom.ProtocolPrescriptionVO;
import com.drstrong.health.common.vo.team.DoctorTeamRecommendResponse;
import com.drstrong.health.order.model.vo.RecomMaxEndTimeVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.doctor.DoctorWorkDetailBO;
import com.naiterui.ehp.bp.bo.recommend.DrBaseBusinessDataBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomDetailBO;
import com.naiterui.ehp.bp.domain.activity.ActivityRecord;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bp.domain.group.PatientActGroupRelavantRecomInfoVO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityReleationVO;
import com.naiterui.ehp.bs.doctor.vo.activity.ActivityTemplateVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-06-28 15:26
 * @since 1.0.0
 */
@FeignClient(name = ServiceNameConstants.RECOMMEND, configuration = FeignConfiguration.class)
public interface RecomFeginClient {

    @PostMapping("inner/dr/recom/details")
    List<MedicationRecomDetailBO> getRecomDetails(@RequestParam("recommendIds") String recommendIds);

    @PostMapping("inner/dr/recom/specifyday")
    List<MedicationRecomBO> getSpecifydayRecom(@RequestParam("recomStatus") Integer recomStatus, @RequestParam("start") String start,
                                               @RequestParam("end") String end);

    @GetMapping({"/inner/recom/getserial"})
    String getserial(@RequestParam("recomId")Long recomId,@RequestParam("recomType")Integer recomType) throws BusinessException;
    /**
     * 创建电子签名医生账户
     *
     * @param doctorId
     *
     * @return
     */
    @PostMapping("inner/dr/recom/esign/user/add")
    void esignDoctorAdd(@RequestParam("doctorId") Long doctorId) throws BusinessException;

    /**
     * 修改电子签名通知手机号
     *
     * @param doctorId
     * @param phone
     *
     * @return
     */
    @PostMapping("inner/dr/recom/esign/phone/modify")
    void esignPhoneModify(@RequestParam("doctorId") Long doctorId,
                          @RequestParam("phone") String phone) throws BusinessException;

    @PostMapping("inner/recom/cms/esign/pharmacist/add")
    void esignAddPharmacist(@RequestParam("pharmacistId") Long pharmacistId,
                            @RequestParam("name") String name,
                            @RequestParam("idCard") String idCard,
                            @RequestParam("phone") String phone) throws BusinessException;

    @RequestMapping("inner/doctor/business/data")
    DrBaseBusinessDataBO getDrBaseBusinessData(@RequestParam("doctorId") Long doctorId) throws BusinessException;

    @RequestMapping("inner/recom/list/get")
    List<MedicationRecomBO> getRecomList(@RequestParam("recomIds") String recomIds) throws BusinessException;


    /**
     * 获取医生当月通过审核处方数
     * @param doctorId
     * @return
     * @throws BusinessException
     */
    @RequestMapping("inner/doctor/recommend/data")
    DoctorWorkDetailBO getRecomCount(@RequestParam("doctorId") Long doctorId) throws BusinessException;
    /**
     * 当前是否有效活动
     * @param type
     * @return
     */
    @GetMapping(value = "inner/activityTemplate/ifExistValidActivity")
    boolean ifExistValidActivity(@RequestParam("type") Integer type);

    /**
     * 有效活动列表
     * @param type
     * @return
     */
    @GetMapping(value = "inner/activityTemplate/getValidActivityList")
    List<ActivityTemplateVO> validActivityList(@RequestParam("type") Integer type);

    /**
     * 活动药品列表
     * @param activityTemplateId
     * @return
     */
    @GetMapping(value = "inner/activityTemplate/medication/list")
    List<ActivityReleationVO> activityMedicationList(@RequestParam("activityTemplateId") Long activityTemplateId);


    /**
     * 批量获取医患是否建档
     * 如果返回结果的map中存在doctorId_patientId对应的key，则表示已建档；不存在，未建档；
     *
     * @param doctorId   医生id
     * @param patientIds 患者id
     * @return {@link Map}<{@link String}, {@link Long}>     key：doctorId_patientId
     */
    @PostMapping("inner/prescription/recom/batchGetDoctorPatientArchive")
    Map<String, Long> batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(@RequestParam("doctorId") Long doctorId,
                                                                             @RequestBody Set<Long> patientIds);
    /**
     * 西药处方查询医生的用药到期患者
     *
     */
    @GetMapping(value = "inner/drugremind/getDrugByDoctorIdAndDate")
    List<RecomMaxEndTimeVO> getDrugByDoctorIdAndDate(@RequestParam("doctorId") Long doctorId);

    /**
     * 获取该医生的建档患者id
     */
    @GetMapping("inner/drugremind/getPatientIdArchiveListByDoctorId")
    List<Long> getPatientIdArchiveListByDoctorId(@RequestParam("doctorId") Long doctorId);

    /**
     * 线下处方查询医生的用药到期患者
     */
    @GetMapping("inner/drugremind/getOfflineDrugByDoctorIdAndDate")
    List<RecomMaxEndTimeVO> getOfflineDrugByDoctorIdAndDate(@RequestParam("doctorId") Long doctorId);

    /**
     * 重新生成处方签章
     */
    @PostMapping("inner/dr/recom/esign/seal/dr/modify")
    void eSignSealModify(@RequestParam("doctorId") Long doctorId, @RequestParam("doctorName") String doctorName, @RequestParam("agencyId") Integer agencyId);


    /**
     * 根据处方笺获取活动信息  可能不是不是临观活动
     */
    @ApiOperation(value = "根据处方笺获取活动记录信息")
    @GetMapping("/inner/activity/info/new")
    ActivityRecord getActivityRecordFromAll(@RequestParam("serialNumber") String serialNumber);

    /**
     * 筛选出有正在进行临观随访的患者
     * @param activityId
     * @param ucDoctorId
     * @param ucPatientIdList
     * @return
     */
    @ApiOperation(value = "筛选出有正在进行临观随访的患者")
    @PostMapping("/inner/activity/getPatientsActivityFollowUp")
    List<Long> getPatientsActivityFollowUp(@RequestParam("activityId") Long activityId, @RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientIdList") List<Long> ucPatientIdList);

    @ApiOperation(value = "根据id查询组名称")
    @PostMapping("/inner/activity/getActivityGroupNameById")
    String getActivityGroupNameById(@RequestParam("activityId") Long activityId);

    @ApiOperation(value = "根据临观活动id集合批量查询组名称")
    @PostMapping("/inner/activity/getActivityGroupNameListByIdList")
    List<ActivityRecordBaseInfoVO> getActivityGroupNameListByIdList(@RequestParam("activityIdList") List<Long> activityIdList);

    @ApiOperation(value = "获取临观活动列表")
    @GetMapping("/inner/activity/getActivityRecordList")
    List<ActivityRecordBaseInfoVO> getActivityRecordList(@RequestParam("agencyId") Integer agencyId);

    @ApiOperation(value = "获取临观历史活动信息")
    @GetMapping("/inner/activity/getActivityHistoryRecordById")
    ActivityRecordBaseInfoVO getActivityHistoryRecordById(@RequestParam("activityTemplateId") Long activityTemplateId);

    @ApiOperation(value = "查询患者临观组关联处方")
    @PostMapping("/inner/activity/getPatientJoinActGroupRelavantRecom")
    String getPatientJoinActGroupRelavantRecom(@RequestParam("activityId") Long activityId, @RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId);

    @ApiOperation(value = "查询患者临观组关联处方")
    @PostMapping("/inner/activity/getPatientActGroupRelavantRecomList")
    List<PatientActGroupRelavantRecomInfoVO> getPatientActGroupRelavantRecomList(@RequestParam("activityId") Long activityId, @RequestParam("patientIdList") List<Long> patientIdList, @RequestParam("doctorId") Long doctorId);

    @ApiOperation(value = "查询临观活动状态是否正常")
    @GetMapping("/inner/activity/checkActivityIsCommon")
    Boolean checkActivityIsCommon(@RequestParam("activityId") Long activityId);

    @ApiOperation(value = "根据处方笺编号获取临观活动id")
    @PostMapping("/inner/activity/getActivityIdBySerialNumber")
    Long getActivityIdBySerialNumber(@RequestParam("serialNumber") String serialNumber);


    /**
     * 批量查询协定方名称
     *
     * @param prescriptionSnList
     * @return
     */
    @PostMapping("inner/prescription/batchQueryXdfName")
    Map<String, String> batchQueryXdfName(@RequestBody List<String> prescriptionSnList);

    /**
     * 【医生端】-协定方列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/main/prescription/aggPageQuery")
    ResponseVO<PageResult<QueryPagePrescriptionVO>> aggPageQuery(@RequestBody QueryPrescriptionReq request);

    /**
     * 【医生端】-协定方列表
     *
     * @param request
     * @return
     */
    @PostMapping("/inner/main/prescription/simpleAggPageQuery")
    ResponseVO<PageResult<QueryPagePrescriptionVO>> simpleAggPageQuery(@RequestBody QueryPrescriptionReq request);

    /**
     * 根据诊断名模糊查询诊断id
     *
     * @param diagnosisName
     * @return
     */
    @PostMapping("/inner/diagnosis/selectIdByDiagnosisName")
    ResponseVO<Set<Long>> selectIdByDiagnosisName(@RequestParam("diagnosisName") String diagnosisName);

    /**
     * 查询平台推荐处方
     *
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    @PostMapping("/inner/recommended/prescription/doctor/list")
    ResponseVO<PageVO<DrPrescriptionRecommendVO>> doctorPrescriptionRecomListV2(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);


    /**
     * 查询平台推荐处方
     *
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    @PostMapping("/inner/recommended/prescription/doctor/single/list")
    ResponseVO<PageVO<DrPrescriptionRecommendVO>> singlePrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);

    /**
     * 查询我的推荐处方
     *
     * @param drPrescriptionRecommendListDTO
     * @return
     */
    @PostMapping("/inner/recommended/prescription/doctor/my/list")
    ResponseVO<PageVO<DrPrescriptionRecommendVO>> doctorPrescriptionRecomList(@RequestBody @Valid DrPrescriptionRecommendListDTO drPrescriptionRecommendListDTO);
    /**
     * 查询常用中药方
     *
     * @param queryVO
     * @return
     */
    @PostMapping("/inner/chinese/custom/prescription/list")
    ResponseVO<PageResult<ChineseCustomPrescriptionSubVO>> chineseCustomPrescription(@RequestBody ChineseCustomPrescriptionQueryVO queryVO);

    /**
     * 查询常用中药方不分页
     *
     * @param queryVO
     * @return
     */
    @PostMapping("/inner/chinese/custom/prescription/list/v2")
    ResponseVO<ChineseCustomPrescriptionSubVO> chineseCustomPrescriptionV2(@RequestBody ChineseCustomPrescriptionQueryVO queryVO);

    /**
     * 查询常用西药方
     *
     * @param queryVO
     * @return
     */
    @PostMapping("/inner/hotRecom/group/list")
    ResponseVO<PageResult<HotRecomInfoVO>> westernCustomPrescription(@RequestBody WesternCustomPrescriptionQueryVO queryVO);

    /**
     * 查询常用西药方
     *
     * @param queryVO
     * @return
     */
    @PostMapping("/inner/hotRecom/group/list/v2")
    ResponseVO<HotRecomInfoVO> westernCustomPrescriptionV2(@RequestBody WesternCustomPrescriptionQueryVO queryVO);


    @ApiOperation("习惯用药协定方查询")
    @PostMapping("/inner/main/prescription/habitualMedication/agreementQuery")
    ResponseVO<ProtocolPrescriptionVO> queryAgreementForHabitualMedication(@RequestBody QueryHabitualMedicationReq queryHabitualMedicationReq);

    @ApiOperation("根据协定方编号判断协定方是否存在")
    @GetMapping("/inner/main/prescription/isExistBySn")
    ResponseVO<Boolean> isExistBySn(@RequestParam("prescriptionSn") String prescriptionSn);

    /**
     * 空中药房—搜索查询推荐方
     *
     * @param prescriptionRecommendedReq
     * @return
     */
    @ApiOperation("空中药房—搜索查询推荐方")
    @PostMapping("/inner/main/prescription/air-pharmacy/searchCombinationPrescriptionPage")
    ResponseVO<PageResult<PrescriptionRecommendedVO>> searchCombinationPrescriptionPageByAirPharmacy(@RequestBody PrescriptionRecommendedReq prescriptionRecommendedReq);

    @ApiOperation("根据诊断/证型名称查询所有诊断/证型")
    @PostMapping("/inner/diagnosis/selectDiagnosisVOList")
    ResponseVO<DiagnosisVO> selectDiagnosisVOList(@RequestParam("searchKey") String searchKey);

    @ApiOperation("空中药房/智能处方—判断当前搜索类型")
    @GetMapping("/inner/main/prescription/air-pharmacy/getSearchTypeByKey")
    Integer getSearchTypeByKeyAndAirPharmacy(@RequestParam("searchKey") String searchKey);

    @ApiOperation(value = "治疗方案列表基本信息查询")
    @PostMapping("/inner/recommended/prescription/parent/info/list")
    List<DoctorTeamRecommendResponse> parentPrescriptionRecomList(@RequestBody List<String> parentSnList);

}
