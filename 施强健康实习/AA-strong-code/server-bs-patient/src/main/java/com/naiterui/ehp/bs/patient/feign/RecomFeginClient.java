package com.naiterui.ehp.bs.patient.feign;

import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.PreWaitBuyAiAgentServiceMqMsg;
import com.drstrong.health.common.request.patient.PatientDiseaseCountRequest;
import com.drstrong.health.common.response.patient.LastPatientInfoVo;
import com.drstrong.health.common.vo.*;
import com.drstrong.health.common.vo.prescription.PatientPrescriptionVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.recommend.MedicationRecomPaBO;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import com.naiterui.ehp.bs.patient.dto.recommend.LatestPrescriptionDoctorDTO;
import com.naiterui.ehp.bs.patient.vo.dto.MedicationRecomDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author guoyongxiang
 * @date 2019-06-28 15:26
 * @since 1.0.0
 */
@FeignClient(name = "health-recommend", configuration = FeignConfiguration.class)
public interface RecomFeginClient {

    /**
     * 患者获取推荐列表
     *
     * @param patientId
     * @param doctorId
     * @param consultId
     * @param page
     * @param num
     * @return
     */
    @PostMapping("inner/pt/recom/drugList")
    PageVO<MedicationRecomPaBO> getRecomDrugList(
            @RequestParam("patientId") Long patientId,
            @RequestParam("doctorId") Long doctorId,
            @RequestParam("consultId") Long consultId,
            @RequestParam("page") Integer page,
            @RequestParam("num") Integer num);

    /**
     * 获取处方信息(类型,价格)
     *
     * @param id
     * @param type 1:中药/西药  2:健康辅助方
     * @return
     */
    @PostMapping("inner/pt/recom/getRecomInfo")
    MedicationRecomDTO getRecomInfo(@RequestParam("id") Long id, @RequestParam("type") int type);

    @PostMapping("inner/pt/recom/getUnitePrescriptionDetail")
    MedicationRecomDTO getUnitePrescriptionDetail(@RequestParam("prescriptionSn") String prescriptionSn);

    /**
     * 是否存在处方
     *
     * @param patientId
     * @return
     */
    @GetMapping("inner/pt/recom/ifExistRecom")
    boolean getIfExistRecomByPatientId(@RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId);


    /**
     * 获取患者最新一次处方的医生信息
     *
     * @param ucPatientId
     * @return
     */
    @GetMapping("inner/pt/recom/getLatestPrescriptionDoctor")
    LatestPrescriptionDoctorDTO getLatestPrescriptionDoctor(@RequestParam("ucPatientId") Long ucPatientId);

    @PostMapping("inner/prescription/recom/batchGetDoctorPatientArchive")
    Map<String, Long> batchGetDoctorPatientArchiveMapByDoctorIdAndPatientIds(@RequestParam("doctorId") Long doctorId,
                                                                             @RequestBody Set<Long> patientIds);

    @PostMapping("inner/prescription/getRecomDTOByUcDoctorIdAndUcPatientIdAndTime")
    List<MedicationRecommendDTO> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(@RequestParam("ucDoctorId") Long ucDoctorId,
                                                                              @RequestParam("ucPatientId") Long ucPatientId,
                                                                              @RequestParam("timeFrom") String timeFrom,
                                                                              @RequestParam("timeTo") String timeTo);

    @ApiOperation("通过处方sn查询关联的amr")
    @PostMapping("/inner/recommend/getAmrListByPrescriptionSns")
    List<AmrRelationPrescriptionVO> getAmrListByPrescriptionSns(@RequestBody List<String> prescriptionSns);

    @GetMapping("/inner/recommend/selectMedicationRecommendRecentlyResponseVO")
    @ApiOperation(value = "根据医患信息查询最后一次开方", httpMethod = "GET")
    MedicationRecommendDTO selectMedicationRecommendRecentlyResponseVO(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId);

    @ApiOperation("联合处方详情")
    @GetMapping("/inner/unite/prescriptionDetail")
    List<PrescriptionUnpaidBacklogVO.UnpaidPrescriptionDetail> getUnitePrescriptionDetail(@RequestParam("prescriptionSnList") List<String> prescriptionSnList);

    @ApiOperation("续方提醒联合处方详情")
    @GetMapping("/inner/xufangRemindPrescriptionInfo")
    List<XufangRemindBacklogVO> getXufangRemindPrescriptionInfo(@RequestParam("prescriptionSnList") List<String> prescriptionSnList);

    @ApiOperation("疗效跟踪处方详情")
    @GetMapping("/inner/efficacyFollowupPrescriptionInfo")
    List<EfficacyFollowupBacklogVO> getEfficacyFollowupPrescriptionInfo(@RequestParam("serialNumberList") List<String> serialNumberList);

    @ApiOperation("患者治疗方案信息")
    @GetMapping("/inner/patientPrescriptionInfo")
    @ResponseBody
    PageResult<PatientPrescriptionVO> getPatientPrescriptionInfo(@RequestParam(value = "doctorUcId") Long doctorUcId,
                                                                 @RequestParam(value = "pageNo") Integer pageNo,
                                                                 @RequestParam(value = "pageSize") Integer pageSize,
                                                                 @RequestParam("patientUcId") Long patientUcId);

    @ApiOperation("患者治疗方案信息")
    @GetMapping("/inner/patientPrescriptionInfo/v2")
    @ResponseBody
    PageResult<PatientPrescriptionVO> getPatientPrescriptionInfoV2(@RequestParam(value = "doctorUcId") Long doctorUcId,
                                                                       @RequestParam(value = "patientProfileSearchKey" , required = false) String patientProfileSearchKey,
                                                                       @RequestParam(value = "pageNo") Integer pageNo,
                                                                       @RequestParam(value = "pageSize") Integer pageSize,
                                                                       @RequestParam("patientUcId") Long patientUcId);

    @ApiOperation("查询最近一次处方中的患者名称")
    @GetMapping("/inner/recommend/lastPatientInfo")
    LastPatientInfoVo recommendLastPatientInfo(@RequestParam("ucDoctorId") Long ucDoctorId,
                                               @RequestParam("ucPatientId") Long ucPatientId);

    @ApiOperation("患者处方中的诊断统计")
    @PostMapping("/inner/recommend/patient/disease/count")
    PatientDiseaseCountInfoVo patientRecommendDiseaseCount(@RequestBody PatientDiseaseCountRequest patientDiseaseCountRequest);

    @PostMapping("/inner/recommend/ai/saveAiAgentAndMsgSendCommonService")
    Result<Void> saveAiAgentAndMsgSendCommonService(@RequestBody PreWaitBuyAiAgentServiceMqMsg aiAgentServiceMqMsg);
}
