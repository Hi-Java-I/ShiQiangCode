package com.drstrong.health.assistant.feign;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.prescription.HealthPrescirptUnCureDTO;
import com.drstrong.health.common.dto.prescription.OfflinePrescriptionTimeDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.dto.recommend.PrescriptionEffectivenessDTO;
import com.drstrong.health.common.followup.FollowUpMedicationScheduleVO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.PrescriptionEffectivenessRequest;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import com.drstrong.health.common.request.prescription.DetermineEffectivenessReq;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.DoctorPatientBuyStateVO;
import com.drstrong.health.common.vo.prescription.PresActivityInfoBO;
import com.drstrong.health.common.vo.prescription.PresActivityRelationInfoBO;
import com.drstrong.health.common.vo.prescription.PrescriptionRecomVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.order.model.dto.OrderDeliveryDTO;
import com.drstrong.health.order.model.old.MedicationRecom;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface IRecomRemoteFeignClient {

    @RequestMapping("/inner/recom/getRecomVOBySerialNumberList")
    @ResponseBody
    ResponseVO<MedicationRecomBO> getRecomVOBySerialNumberList(@RequestBody List<String> recomSerialNumbers);

    @PostMapping("inner/selectOrderDeliveryDTOList")
    @ResponseBody
    @ApiOperation("通过开始时间获取线上有效用药周期")
    ResponseVO<OrderDeliveryDTO> selectOrderDeliveryDTOList(@RequestParam("dateFrom")Long dateFrom,
                                                                         @RequestParam("dateTo")Long dateTo);

    @GetMapping({"/inner/activity/getPresNoteInActivity"})
    @ApiOperation("根据处方笺编号获取处方活动标签【批量】")
    Map<String, Integer> getPresNoteIfExistActivity(@RequestParam("serials") List<String> serials);

    @GetMapping({"/inner/activity/getRecomOfflineFlag"})
    @ApiOperation("获取1小时内线下处方是否开具")
    Boolean getRecomOfflineFlag(@RequestParam("doctorId") Long doctorId,@RequestParam("patientId") Long patientId,@RequestParam("times")String times);

    @GetMapping("/inner/activity/relation/infos")
    List<PresActivityRelationInfoBO> getActivityRelationBySerialNumbers(@RequestParam("serialNumbers") List<String> serialNumbers);


    /**
     * 获取处方诊断
     * @param presId
     * @return
     */
    @GetMapping("/inner/prescription/online/presInfo")
    PresActivityInfoBO getOnlinePresInfo(@RequestParam("presId") Long presId);

    /**
     * 获取线下处方相关信息
     * @param presId
     * @return
     */
    @GetMapping("/inner/prescription/offline/presInfo")
    PresActivityInfoBO getOfflinePresInfo(@RequestParam("presId") Long presId);


    @PostMapping("inner/prescription/recom/getDoctorPatientArchiveByUcId")
    Integer getDoctorPatientArchiveByUcId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId);

    /**
     * 根据处方id、处方类型获取用药计划
     * @return
     */
    @GetMapping("/inner/prescription/getPatientMedicationScheduleByRecomIdAndRecomType")
    Result<FollowUpMedicationScheduleVO> getPatientMedicationScheduleByRecomIdAndRecomType(@RequestParam("recomId") Long recomId, @RequestParam("recomType") Integer recomType);

    /**
     * 通过时间段查询 患者 线下处方 SN
     * @param timeFrom 开始时间
     * @param timeTo 结束时间
     * @param ucPatientId 患者用户中心ID
     * @param businessId 记录人ID
     * @param uploadType 上传人类型 1-患者 2-医生 3-销售 4-医生助手
     * @return 编号List
     */
    @GetMapping("/inner/offline-prescription/getRecommend/getSnByTime")
    CommonResponse<List<String>> getSnByTime(
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
            ,@RequestParam("ucPatientId")Long ucPatientId
            ,@RequestParam(value = "businessId",required = false)Long businessId
            ,@RequestParam(value = "uploadType",required = false) Integer uploadType);

    /**
     * 通过SN查询用药时间
     * @param snList 线下处方编号
     * @return 用药时间
     */
    @PostMapping("/inner/offline-prescription/getRecommend/getOfflinePrescriptionTimeDTOBySn")
    CommonResponse<List<OfflinePrescriptionTimeDTO>> getOfflinePrescriptionTimeDTOBySn(@RequestBody Collection<String> snList);


    @RequestMapping("/inner/medication/require/getApplyStatus")
    @ApiOperation(value = "获取求药状态", httpMethod = "POST")
    Result<Integer> getStatus(@RequestParam("requireId")Long requireId);

    @RequestMapping("inner/medication/require/getRecomByUcDoctorIdAndUcPatientIdAndTime")
    @ApiOperation(value = "获取时间段内处方", httpMethod = "GET")
    Result<List<SimpleRecomVO>> getRecomByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    );


    @RequestMapping("inner/medication/require/getRecomDTOByUcDoctorIdAndUcPatientIdAndTime")
    @ApiOperation(value = "获取时间段内处方", httpMethod = "GET")
    Result<List<MedicationRecommendDTO>> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    );
    @PostMapping("/inner/dr/recom/getNewDoctorIdListByLocalDate")
    @ApiOperation(value = "根据时间获取已备案医生id集合", httpMethod = "POST")
    CommonResponse<List<Long>> getNewDoctorIdListByLocalDate(@RequestParam("localDate") LocalDate localDate);


    @PostMapping("/inner/medicationSchedule/getFollowUpRemindSchedule")
    @ResponseBody
    @ApiOperation("获取复诊预约的用药周期")
    Result<List<PatientMedicationSchedule>> getFollowUpRemindSchedule();

    @PostMapping("/inner/medicationSchedule/getFutureNotJudgeSchedule")
    @ResponseBody
    @ApiOperation("获取未来3天未判定的用药计划")
    Result<List<PatientMedicationSchedule>> getFutureNotJudgeSchedule();

    @RequestMapping("/inner/medication/require/getYesterdayMedicationRequires")
    @ApiOperation(value = "根据患者id集合获取昨天的续方申请单", httpMethod = "POST")
    Result<List<MedicationRequireBO>> getYesterdayMedicationRequires(@RequestBody Set<Long> patientIds);


    @PostMapping("inner/medication/require/selectMedicationRequireDTOByWorkOrderPerformanceRequest")
    @ApiOperation(value = "通过工单信息续方申请查询", httpMethod = "GET")
    Result<List<MedicationRequireDTO>> selectMedicationRequireDTOByWorkOrderPerformanceRequest(@RequestBody WorkOrderPerformanceRequest request);

    @PostMapping("/inner/medication/require/checkEffectiveMedicationScheduleStatusByOfflineCaseId")
    @ApiOperation(value = "根据线下病历id查询是否存在有效的用药计划", httpMethod = "POST")
    Result<Boolean> checkEffectiveAndNotExpiredMedicationScheduleStatusByOfflineCaseId(@RequestParam("offlineCaseId") String offlineCaseId);


    @PostMapping("/inner/recommend/prescription/effectiveness/selectPrescriptionEffectivenessDTOByFollowUpPlanIdList")
    @ApiOperation(value = "通过用followId 查询判定结果", httpMethod = "POST")
    Result<List<PrescriptionEffectivenessDTO>> selectPrescriptionEffectivenessDTOByFollowUpPlanIdList(@RequestBody List<Long> followUpPlanIdList);


    @PostMapping("/inner/recommend/prescription/effectiveness/selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest")
    @ApiOperation(value = "处方有效率相关查询", httpMethod = "POST")
    Result<List<PrescriptionEffectivenessDTO>> selectPrescriptionEffectivenessDTOByPrescriptionEffectivenessRequest(@RequestBody PrescriptionEffectivenessRequest request);

    @GetMapping("/inner/recom/getRecomStatus")
    @ApiOperation(value = "获取处方状态", httpMethod = "POST")
    Result<Integer> getRecomStatus(@RequestParam("recomId") Long recomId);


    @GetMapping("/inner/recommend/prescription/effectiveness/checkDetermineEffectiveness")
    @ApiOperation(value = "根据随访ID判定其关联的所有处方是否存在", httpMethod = "GET")
    Result<Boolean> checkDetermineEffectiveness(@RequestParam ("followupPlanId") Long followupPlanId);

    @PostMapping("/inner/medication/require/getRecomDTOByRequest")
    @ApiOperation(value = "根据请求实体类查询处方信息", httpMethod = "POST")
    Result<List<MedicationRecommendDTO>> getRecomDTOByRequest(@RequestBody RecomQueryRequest request);

    @PostMapping("/inner/recommend/filterInvalid")
    @ApiOperation(value = "过滤出已作废、失效的处方ID", httpMethod = "POST")
    Result<List<Long>> filterInvalidRecommend(@RequestBody List<Long> recomIds);

    @GetMapping("/inner/main/prescription/recom/getPrescriptionRecomById")
    @ApiOperation(value = "查询推荐处方详情", httpMethod = "GET")
    Result<PrescriptionRecomVO> getPrescriptionRecomById(@RequestParam("prescriptionRecomId") Long prescriptionRecomId);

    @PostMapping("/inner/postsale/medication/getBySerialNumbers")
    @ApiOperation(value = "根据处方笺编号查询处方", httpMethod = "POST")
    Result<List<MedicationRecom>> getBySerialNumbers(@RequestBody Set<String> serialNumbers);

    @PostMapping("/inner/recommend/prescription/effectiveness/determineOrUpdateEffectiveness")
    @ApiOperation(value = "处方判定内部接口", httpMethod = "POST")
    CommonResponse<Void> determineOrUpdateEffectiveness(@RequestBody DetermineEffectivenessReq req);

    @GetMapping("/inner/main/prescription/queryMedicationEndTimeByMedicationScheduleId")
    @ApiOperation(value = "根据用药计划id查询卡片列表", httpMethod = "GET")
    Result<Date> queryMedicationEndTimeByMedicationScheduleId(@RequestParam("medicationScheduleId") Long medicationScheduleId);

    @PostMapping("/inner/recommend/prescription/effectiveness/systemDetermining")
    @ApiOperation(value = "疗效反馈卡片推送校验", httpMethod = "POST")
    CommonResponse<Boolean> systemDetermining(@RequestBody DetermineEffectivenessReq req);

    @GetMapping("/inner/recommend/selectConsultSetCancelCure")
    @ApiOperation(value = "需求跟踪-患者问诊后开具处方无复诊日期", httpMethod = "GET")
    Result<List<MedicationRecommendDTO>> selectConsultSetCancelCure(@RequestParam("localDate") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime createTime);

    @GetMapping("/inner/recommend/selectMedicationRecommendRecently")
    @ApiOperation(value = "根据医患信息查询最后一次开方", httpMethod = "GET")
    Result<MedicationRecommendDTO> selectMedicationRecommendRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @GetMapping("/inner/recommend/selectOnlyHealthSetCancelCure")
    @ApiOperation(value = "单开健康辅助方无复诊日期", httpMethod = "GET")
    Result<List<HealthPrescirptUnCureDTO>> selectOnlyHealthSetCancelCure(@RequestParam("localDateTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime localDateTime);

    @GetMapping("/inner/recommend/selectHealthRecommendRecently")
    @ApiOperation(value = "最后一次单开健康辅助方无复诊日期", httpMethod = "GET")
    Result<HealthPrescirptUnCureDTO> selectHealthRecommendRecently(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @ApiOperation(value = "失效预病历")
    @PostMapping("/inner/accompany/loseEfficacyAdvanceMedicalRecordById")
    Result<Void> loseEfficacyAdvanceMedicalRecordById(@RequestBody Long id);

    @ApiOperation(value = "查询预病历类型")
    @GetMapping("inner/recommend/getAdvanceMedicalRecordTypeById")
    Result<Integer> getAdvanceMedicalRecordTypeById(@RequestParam("id") Long id);

    @PostMapping("/inner/recommend/prescription-instance-relation/list-by-parentSn")
    @ApiOperation(value = "查询处方实例关系")
    Result<List<PrescriptionInstanceRelationResponse>> listByParentSn(@RequestBody Set<String> parentInstanceSnList);

    @PostMapping("/inner/medication/require/listRequireByIds")
    @ApiOperation(value = "查询续方详情")
    Result<List<MedicationRequireDTO>> listRequireByIds(@RequestBody List<Long> idList);

    @ApiOperation(value = "查询医患待购处方")
    @GetMapping("inner/recommend/getWaitBuyParentSnByUcDoctorIdAndUcPatientId")
    Result<List<String>> getWaitBuyParentSnByUcDoctorIdAndUcPatientId(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @PostMapping("/inner/recommend/ai/stopPreWaitBuyAiAgentService")
    Result<Void> stopPreWaitBuyAiAgentService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);

    @PostMapping("/inner/recommend/ai/saveAiAgentAndMsgSendCommonService")
    Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);

    @GetMapping("/inner/medication/require/buyState/list")
    Result<List<DoctorPatientBuyStateVO>> intentMedicationBuyState();


}
