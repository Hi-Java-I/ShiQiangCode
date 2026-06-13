package com.naiterui.ehp.bs.recommend.controller.inner;

import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.dto.recommend.MedicationRequireDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PreOrSupMedicalRecordsRequest;
import com.drstrong.health.common.request.RequireFeeRequest;
import com.drstrong.health.common.request.WorkOrderPerformanceRequest;
import com.drstrong.health.common.request.prescription.QueryPrescriptionRequest;
import com.drstrong.health.common.request.prescription.RecomQueryRequest;
import com.drstrong.health.common.response.PreOrSupMedicalRecordsResponse;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.vo.prescription.UnifiedPrescriptionInstanceInfoVO;
import com.drstrong.health.common.vo.recom.SimpleRecomVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.recommend.MedicationRequireBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.MedicationRequire;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.service.IMedicationRequireService;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;
import com.naiterui.ehp.bs.recommend.service.postsaleservice.MedicationService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.require.InMedicationRequireVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 患者购药请求控制层
 *
 * @author xialiang
 * @date 2021-8-19 16:03:49
 */
@Api(tags = Tags.REQUIRE)
@RestController
@RequestMapping("inner/medication/require/")
public class InnerMedicationRequireController {
    private static final Logger LOGGER = LoggerFactory.getLogger(InnerMedicationRequireController.class);

    @Autowired
    private IMedicationRequireService medicationRequireService;
    @Autowired
    private IPrescriptionService prescriptionService;
    @Resource
    private IRecomService recomService;

    @Autowired
    private MedicationService medicationService;

    @Resource
    private IAssistService assistService;


    @RequestMapping("patient/again")
    @ApiOperation(value = "患者端申请再次购买", notes = "患者端失效和已购买处方再次求药接口", httpMethod = "POST", tags = { Tags.REQUIRE_APPLY + Tags.WX})
    @ApiImplicitParams({ @ApiImplicitParam(name = "recommendId", value = "原推荐单ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<Void> againRequire(Long patientId, Long recommendId) throws BusinessException {
        if (patientId == null || recommendId == null) {
            LOGGER.error("againRequire ERROR ; illegal param : patientId={},recommendId={}", patientId, recommendId);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        try {
            medicationRequireService.addAgainRequire(patientId, recommendId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            throw new BusinessException(e.getCode());
        }
    }

    @RequestMapping("ad-assistant/getMedicationRequireByDoctorIdList")
    @ApiOperation(value = "销售端查询绑定医生的续方信息", httpMethod = "POST")
    public Result<List<InMedicationRequireVO>> getMedicationRequireByDoctorIdList(@RequestParam("ucDoctorIdList") List<Long> ucDoctorIdList) {
        if (ucDoctorIdList.isEmpty()) {
            LOGGER.error("getMedicationRequireByDoctorIdList ERROR ; illegal param : ucDoctorIdList isEmpty");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return Result.success(medicationRequireService.getMedicationRequireByDoctorIdList(ucDoctorIdList));
    }

    @RequestMapping("ad-assistant/getMedicationRequireListByDoctorIdList")
    @ApiOperation(value = "销售端查询绑定医生的续方信息", httpMethod = "GET")
    public Result<List<InMedicationRequireVO>> getMedicationRequireListByDoctorIdList(@RequestParam("ucDoctorIdList") List<Long> ucDoctorIdList) {
        if (ucDoctorIdList.isEmpty()) {
            LOGGER.error("getMedicationRequireByDoctorIdList ERROR ; illegal param : ucDoctorIdList isEmpty");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return Result.success(medicationRequireService.getMedicationRequireListByDoctorIdList(ucDoctorIdList));
    }


    @RequestMapping("ad-assistant/updateMedicationRequireApplyStatus")
    @ApiOperation(value = "变更求药状态", httpMethod = "POST")
    public Result<Void> updateMedicationRequireApplyStatus(@RequestParam("requireId")Long requireId, @RequestParam("applyStatus")Integer applyStatus) {
        medicationRequireService.updateMedicationRequireApplyStatus(requireId,applyStatus);
        return Result.success();
    }


    @RequestMapping("/getApplyStatus")
    @ApiOperation(value = "获取求药状态", httpMethod = "POST")
    public Result<Integer> getStatus(@RequestParam("requireId")Long requireId) {
        MedicationRequire require = medicationRequireService.get(requireId);
        return Result.success(Objects.nonNull(require)?require.getApplyStatus():null);
    }


    @RequestMapping("/getYesterdayMedicationRequires")
    @ApiOperation(value = "根据患者id集合获取昨天的续方申请单", httpMethod = "POST")
    public Result<List<MedicationRequireBO>> getYesterdayMedicationRequires(@RequestBody Set<Long> patientIds) {
        List<MedicationRequireBO> result = medicationRequireService.getYesterdayMedicationRequires(patientIds);
        return Result.success(result);
    }


    @RequestMapping("/getRecomByUcDoctorIdAndUcPatientIdAndTime")
    @ApiOperation(value = "获取时间段内处方", httpMethod = "GET")
    public Result<List<SimpleRecomVO>> getRecomByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    )
    {
        List<SimpleRecomVO> recomVOList = recomService.getRecomByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId,timeFrom,timeTo);
        return Result.success(recomVOList);
    }

    @RequestMapping("/getRecomDTOByUcDoctorIdAndUcPatientIdAndTime")
    @ApiOperation(value = "获取时间段内处方", httpMethod = "GET")
    public Result<List<MedicationRecommendDTO>> getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeFrom
            ,@RequestParam("timeTo") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss" , iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime timeTo
    )
    {
        List<MedicationRecommendDTO> recomVOList = recomService.getRecomDTOByUcDoctorIdAndUcPatientIdAndTime(ucDoctorId, ucPatientId,timeFrom,timeTo);
        return Result.success(recomVOList);
    }


    @RequestMapping("/getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime")
    @ApiOperation(value = "获取时间段内处方(根据时间类型不同）", httpMethod = "GET")
    public Result<List<MedicationRecommendDTO>> getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(
            @RequestParam("ucDoctorId")Long ucDoctorId,
            @RequestParam("ucPatientId")Long ucPatientId,
            @RequestParam("timeFrom")String timeFrom,
            @RequestParam("timeTo")String timeTo
    )
    {
        List<MedicationRecommendDTO> recomVOList = recomService.getRecomDTOByUcDoctorIdAndUcPatientIdAndDateTime(ucDoctorId, ucPatientId,timeFrom,timeTo);
        return Result.success(recomVOList);
    }

    @PostMapping("/selectMedicationRequireDTOByWorkOrderPerformanceRequest")
    @ApiOperation(value = "通过工单信息续方申请查询", httpMethod = "GET")
    public Result<List<MedicationRequireDTO>> selectMedicationRequireDTOByWorkOrderPerformanceRequest(@RequestBody WorkOrderPerformanceRequest request)
    {
        LOGGER.info("selectMedicationRequireDTOByWorkOrderPerformanceRequest request:{}",request);
        List<MedicationRequireDTO> medicationRequireDTOS = medicationRequireService.selectMedicationRequireDTOByWorkOrderPerformanceRequest(request);
        return Result.success(medicationRequireDTOS);
    }

    @PostMapping("/checkEffectiveMedicationScheduleStatusByOfflineCaseId")
    @ApiOperation(value = "根据线下病历id查询是否存在有效的用药计划", httpMethod = "POST")
    public Result<Boolean> checkEffectiveMedicationScheduleStatusByOfflineCaseId(@RequestParam("offlineCaseId") String offlineCaseId) {
        LOGGER.info("checkEffectiveMedicationScheduleStatusByOfflineCaseId request:{}", offlineCaseId);
        Boolean flag = medicationService.checkEffectiveMedicationScheduleStatusByOfflineCaseId(offlineCaseId);
        return Result.success(flag);
    }

    @PostMapping("ad-assistant/getMedicationRequireListByIdList")
    @ApiOperation(value = "根据id查询续方信息", httpMethod = "POST")
    public Result<List<InMedicationRequireVO>> getMedicationRequireListByIdList(@RequestParam("idList") List<Long> idList) {
        if (idList.isEmpty()) {
            LOGGER.error("getMedicationRequireListByIdList ERROR ; illegal param : idList isEmpty");
            throw new BusinessException(BaseExceptionCodes.PARAM_ERROR);
        }
        return Result.success(medicationRequireService.getMedicationRequireListByIdList(idList));
    }

    @PostMapping("/listRequireByIds")
    @ApiOperation(value = "根据ids查询续方信息", httpMethod = "POST")
    public Result<List<MedicationRequireDTO>> listRequireByIds(@RequestBody List<Long> idList) {
        return Result.success(medicationRequireService.listRequireByIds(idList));
    }

    @PostMapping("/workBench/patientLastPrescription")
    @ApiOperation(value = "患者最近处方", httpMethod = "POST")
    public Result<List<UnifiedPrescriptionInstanceInfoVO>> patientLastPrescription(@RequestBody QueryPrescriptionRequest request) {
        return Result.success(assistService.patientLastPrescription(request));
    }

    @GetMapping("/getRecomDTOById")
    @ApiOperation(value = "根据id查询续方信息", httpMethod = "POST")
    public Result<MedicationRecommendDTO> getRecomDTOById(@RequestParam("recomId") Long recomId) {
        return Result.success(medicationRequireService.getRecomDTOById(recomId));
    }

    @RequestMapping("/getRecomDTOByRequest")
    @ApiOperation(value = "根据请求实体类查询处方信息", httpMethod = "POST")
    public Result<List<MedicationRecommendDTO>> getRecomDTOByRequest(@RequestBody RecomQueryRequest request) {
        List<MedicationRecommendDTO> recomVOList = recomService.getRecomDTOByRequest(request);
        return Result.success(recomVOList);
    }

    @GetMapping("/qiwei/alert/export")
    @ApiOperation(value = "续方库存不足导出", httpMethod = "GET")
    public void exportStockNotEnough(@RequestParam("date") String date, HttpServletRequest request, HttpServletResponse response) throws BusinessException {
        medicationRequireService.exportStockNotEnough(date, request, response);
    }

    @PostMapping("/getFee")
    @ApiOperation(value = "续方场景获取诊疗费", httpMethod = "POST")
    @ResponseBody
    public ResponseVO<TreatmentServiceFeeSettingLogResponse> getFee(@RequestBody RequireFeeRequest request) {
        return PublicService.returnResponseVO(medicationRequireService.getFee(request));
    }
}
