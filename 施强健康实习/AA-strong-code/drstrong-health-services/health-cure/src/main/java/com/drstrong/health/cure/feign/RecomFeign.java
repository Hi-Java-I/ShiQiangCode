package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.RevisitRemindInfoAndPatientInfoDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.response.prescription.PrescriptionInstanceRelationResponse;
import com.drstrong.health.common.vo.UniteStatusVO;
import com.drstrong.health.common.vo.prescription.UnitePrescriptionDetailVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.drstrong.health.cure.dto.LatestPrescriptionDoctorDTO;
import com.drstrong.health.cure.vo.SimpleRecomDiagnosisVO;
import com.drstrong.health.cure.vo.old.ResponseVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomBO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomExtendBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@FeignClient(name = ServiceNameConstants.RECOMMEND)
public interface RecomFeign {

    @RequestMapping("/inner/recom/getRecomVOBySerialNumberList")
    @ResponseBody
    ResponseVO<MedicationRecomBO> getRecomVOBySerialNumberList(@RequestBody List<String> recomSerialNumbers);

    /**
     * 根据医生和患者id获取近一个月的处方诊断信息
     *
     * @param doctorId
     * @param patientId
     * @return {@link ResponseVO< List< SimpleRecomDiagnosisVO>>}
     * @author lx
     * @date 2021/12/9 19:03
     */
    @GetMapping("inner/prescription/recom/list")
    ResponseVO<SimpleRecomDiagnosisVO> getRecomDiagnosisByDoctorIdAndPatientId(@RequestParam("doctorId") Long doctorId,
                                                                               @RequestParam("patientId") Long patientId);


    /**
     * 获取患者最新一次处方的医生信息
     * @param ucPatientId
     * @return
     */
    @GetMapping("inner/pt/recom/getLatestPrescriptionDoctor")
    ResponseVO<LatestPrescriptionDoctorDTO> getLatestPrescriptionDoctor(@RequestParam("ucPatientId") Long ucPatientId);

    /**
     * 批量查询处方信息
     */
    @PostMapping("inner/recom/list")
    @ResponseBody
    ResponseVO<MedicationRecomExtendBO> listRecom(@RequestBody Set<Long> recomIds);

    /**
     * 根据orderSn查询处方IDs
     */
    @PostMapping("inner/recom/getByOrderSn")
    @ResponseBody
    ResponseVO<Long> getRecomByOrderSn(@RequestParam("orderSn") String orderSn);

    @RequestMapping("inner/medication/require/getRecomByUcDoctorIdAndUcPatientIdAndTime")
    @ApiOperation(value = "获取时间段内处方", httpMethod = "GET")
    Result<List<SimpleRecomVO>> getRecomByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom,
            @RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo);

    @GetMapping(value = "/inner/medication/require/getRecomDTOByUcDoctorIdAndUcPatientIdAndTime")
    Result<List<MedicationRecommendDTO>> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                                      @RequestParam("ucPatientId") Long ucPatientId,
                                                                                      @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom,
                                                                                      @RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss", iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo);

    @GetMapping(value = "/inner/medication/require/getRecomDTOById")
    Result<MedicationRecommendDTO> getRecomDTOById(@RequestParam("recomId") Long recomId);

    /**
     * 通过父处方SN查询处方List
     *
     * @param parentInstanceSnList
     * @return
     */
    @PostMapping("/inner/recommend/prescription-instance-relation/list-by-parentSn")
    Result<List<PrescriptionInstanceRelationResponse>> listByParentSn(@RequestBody Set<String> parentInstanceSnList);

    @PostMapping("/inner/recommend/prescription-instance-relation/updateDataForPatientImproveInformation")
    @ApiOperation("用药建议——患者完善信息更新处方信息")
    Result<Void> updateDataForPatientImproveInformation(@RequestBody RevisitRemindInfoAndPatientInfoDTO revisitRemindInfoAndPatientInfoDTO);

    @ApiOperation("联合处方详情")
    @GetMapping("/inner/recommend/main/unite/detail")
    Result<UnitePrescriptionDetailVO> unitePrescriptionDetail(
            @RequestParam(value = "prescriptionSn", required = false) String prescriptionSn,
            @RequestParam(value = "recommendType", required = false) Integer recommendType,
            @RequestParam(value = "instanceId", required = false) Long instanceId) throws BusinessException;

    @PostMapping("/inner/recommend/prescription-instance-relation/advanceRecommendation/preSaveReserveInfo")
    @ApiOperation("用药建议——预保存预约单")
    Result<Void> preSaveReserveInfoForAdvice(@RequestParam("parentSn") String parentSn);

    @PostMapping("/inner/recommend/ai/saveAiAgentAndMsgSendCommonService")
    Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);

    @GetMapping("/inner/unite/detail/check")
    Result<UniteStatusVO> unitePrescriptionDetailCheck(@RequestParam(value = "prescriptionSn") String prescriptionSn,
                                                       @RequestParam(value = "source") Integer source,
                                                       @RequestParam(value = "ucUserId") Long ucUserId);

    @ApiOperation("查询 followUpDisplay 复诊展示状态")
    @GetMapping("/inner/union/getFollowUpDisplay")
    Result<Boolean> getFollowUpDisplay(@RequestParam(value = "prescriptionSn") String prescriptionSn);
}
