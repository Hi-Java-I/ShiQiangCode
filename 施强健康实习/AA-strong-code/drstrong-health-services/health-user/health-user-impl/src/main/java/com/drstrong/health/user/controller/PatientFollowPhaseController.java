package com.drstrong.health.user.controller;

import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientFollowPhaseFacade;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.dto.request.PatientFollowConditionRequest;
import com.drstrong.health.user.dto.request.PatientFollowupPhaseRequest;
import com.drstrong.health.user.dto.request.PatientPhaseQueryRequest;
import com.drstrong.health.user.service.activity.*;
import com.drstrong.health.user.vo.PatientFollowupPhaseVO;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/patient/follow/phase")
public class PatientFollowPhaseController implements PatientFollowPhaseFacade {

    @Resource
    private IPatientFollowupPhaseService patientFollowupPhaseService;

    @PostMapping("/save/patientFollowPhase")
    public Result<Long> savePatientFollowupPhase(@RequestBody PatientFollowupPhaseDTO followupPhaseDTO) {
        return Result.success(patientFollowupPhaseService.savePatientFollowupPhase(followupPhaseDTO));
    }

    @PostMapping("/query/patientFollowPhase")
    public Result<List<PatientFollowupPhaseVO>> queryPatientFollowupPhase(@RequestBody PatientFollowupQueryDTO patientFollowupQueryDTO) {
        return Result.success(patientFollowupPhaseService.queryPatientFollowupPhase(patientFollowupQueryDTO));
    }

    @GetMapping("/detail")
    public Result<PatientFollowDetailDTO> queryPatienPhaseDetail(@RequestParam("observationGroupId") Long observationGroupId, @RequestParam("patientId") Long patientId, @RequestParam("doctorId") Long doctorId) {
        return Result.success(patientFollowupPhaseService.queryPatienPhaseDetail(observationGroupId, patientId, doctorId));
    }

    @PostMapping("/patient/condition")
    public Result<List<PatientFollowDTO>> queryPatienIdByCondition(@RequestBody PatientFollowConditionRequest patientFollowConditionRequest) {
        return Result.success(patientFollowupPhaseService.queryPatienIdByCondition(patientFollowConditionRequest));
    }

    @PostMapping("/phase")
    public Result<Map<String,List<PatientFollowPhaseDetailDTO>>> queryPatienPhaseByPatientId(@RequestBody PatientPhaseQueryRequest patientPhaseQueryRequest) {
        return Result.success(patientFollowupPhaseService.queryPatienPhaseByPatientId(patientPhaseQueryRequest));
    }

    @PutMapping("/edit/patientFollowPhase")
    public Result<Void> editPatientFollowupPhase(@RequestBody PatientFollowupPhaseDTO followupPhaseDTO) {
        patientFollowupPhaseService.editPatientFollowupPhase(followupPhaseDTO);
        return Result.success();
    }

    @PutMapping("/update/patientFollowPhase")
    public Result<Void> updatePatientFollowupPhase(@RequestBody PatientFollowupPhaseRequest patientFollowupPhaseRequest) {
        patientFollowupPhaseService.updatePatientFollowupPhase(patientFollowupPhaseRequest);
        return Result.success();
    }

    @Override
    public Result<Void> batchSavePatientFollowupPhase(@RequestBody List<PatientGroupDTO> patientGroupDTOS) {
        patientFollowupPhaseService.batchSavePatientFollowupPhase(patientGroupDTOS);
        return Result.success();
    }

    @Override
    public Result<List<PatientFollowupSevenDayQueryVO>> patientFollowPhaseForBeforeAfterSevenDay(PatientFollowupSevenDayQueryDTO queryDTO) {
        return Result.success(patientFollowupPhaseService.patientFollowPhaseForBeforeAfterSevenDay(queryDTO));
    }

    @Override
    public Result<PatientFollowupPhaseVO> queryPatientLastFollowupPhase(PatientFollowupQueryDTO patientFollowupQueryDTO) {
        return Result.success(patientFollowupPhaseService.queryPatientLastFollowupPhase(patientFollowupQueryDTO));
    }

    @Override
    public Result<Void> savePatientFollowupPhaseBatch(@RequestBody List<PatientFollowupPhaseDTO> followupPhaseDTOS) {
        patientFollowupPhaseService.savePatientFollowupPhaseBatch(followupPhaseDTOS);
        return Result.success();
    }

    @Override
    public Result<List<PatientFollowupPhaseVO>> queryProtocolPatientFollowupPhase(PatientFollowupProtocolQueryDTO queryDTO) {
        return Result.success(patientFollowupPhaseService.queryProtocolPatientFollowupPhase(queryDTO));
    }

    @Override
    public Result<List<String>> queryProtocolSyndromeSpecialList() {
        return Result.success(patientFollowupPhaseService.queryProtocolSyndromeSpecialList());
    }

    @Override
    public Result<Boolean> queryProtocolSyndromeRedisKey(Long scaleId, Long patientId) {
        return Result.success(patientFollowupPhaseService.queryProtocolSyndromeRedisKey(scaleId, patientId));
    }

    @Override
    public Result<Boolean> queryProtocolSyndromeRedisKeyIsLock(Long scaleId, Long patientId) {
        return Result.success(patientFollowupPhaseService.queryProtocolSyndromeRedisKeyIsLock(scaleId, patientId));
    }

    @Override
    public Result<Void> setBuildInitRecordRedis(ActivityRecordInitRedisDTO activityRecordInitRedisDTO) {
        patientFollowupPhaseService.setBuildInitRecordRedis(activityRecordInitRedisDTO);
        return Result.success();
    }
}
