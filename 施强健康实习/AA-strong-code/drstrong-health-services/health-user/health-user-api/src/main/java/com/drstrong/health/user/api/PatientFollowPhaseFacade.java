package com.drstrong.health.user.api;

import com.drstrong.health.common.dto.medicationcycle.PatientGroupDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.dto.ActivityRecordInitRedisDTO;
import com.drstrong.health.user.dto.PatientFollowupPhaseDTO;
import com.drstrong.health.user.dto.PatientFollowupProtocolQueryDTO;
import com.drstrong.health.user.dto.PatientFollowupQueryDTO;
import com.drstrong.health.user.dto.PatientFollowupSevenDayQueryDTO;
import com.drstrong.health.user.dto.request.PatientFollowupPhaseRequest;
import com.drstrong.health.user.vo.PatientFollowupPhaseVO;
import com.drstrong.health.user.vo.activity.PatientFollowupSevenDayQueryVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;


@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/patient/follow/phase")
@Api(tags = "随访阶段")
public interface PatientFollowPhaseFacade {

    @PostMapping("/save/patientFollowPhase")
    @ApiOperation(value = "保存心身临观阶段", httpMethod = "POST")
    Result<Long> savePatientFollowupPhase(@RequestBody PatientFollowupPhaseDTO followupPhaseDTO);


    @PostMapping("/query/patientFollowPhase")
    @ApiOperation(value = "查询", httpMethod = "POST")
    Result<List<PatientFollowupPhaseVO>> queryPatientFollowupPhase(@RequestBody PatientFollowupQueryDTO patientFollowupQueryDTO);

    @PutMapping("/edit/patientFollowPhase")
    @ApiOperation(value = "根据阶段ID修改临观阶段", httpMethod = "PUT")
    Result<Void> editPatientFollowupPhase(@RequestBody PatientFollowupPhaseDTO followupPhaseDTO);

    @PutMapping("/update/patientFollowPhase")
    @ApiOperation(value = "根据量表记录ID修改心身临观阶段", httpMethod = "PUT")
    Result<Void> updatePatientFollowupPhase(@RequestBody PatientFollowupPhaseRequest patientFollowupPhaseRequest);

    @PostMapping("/save/batch/patientFollowPhase")
    @ApiOperation(value = "批量保存心身临观阶段", httpMethod = "POST")
    Result<Void> batchSavePatientFollowupPhase(@RequestBody List<PatientGroupDTO> patientGroupDTOS);

    @PostMapping("/query/patientFollowPhaseForBeforeAfterSevenDay")
    @ApiOperation(value = "疗效跟踪、疗效反馈查询最近前后7天是否有量表", httpMethod = "POST")
    Result<List<PatientFollowupSevenDayQueryVO>> patientFollowPhaseForBeforeAfterSevenDay(@RequestBody PatientFollowupSevenDayQueryDTO queryDTO);

    @PostMapping("/query/patientLastFollowPhase")
    @ApiOperation(value = "查询", httpMethod = "POST")
    Result<PatientFollowupPhaseVO> queryPatientLastFollowupPhase(@RequestBody PatientFollowupQueryDTO patientFollowupQueryDTO);

    @PostMapping("/save/savePatientFollowupPhaseBatch")
    @ApiOperation(value = "批量保存心身临观阶段", httpMethod = "POST")
    Result<Void> savePatientFollowupPhaseBatch(@RequestBody List<PatientFollowupPhaseDTO> followupPhaseDTOS);

    @PostMapping("/query/queryProtocolPatientFollowupPhase")
    @ApiOperation(value = "个人信息量表以患者和量表模板为维度进行查询", httpMethod = "POST")
    Result<List<PatientFollowupPhaseVO>> queryProtocolPatientFollowupPhase(@RequestBody PatientFollowupProtocolQueryDTO queryDTO);

    @PostMapping("/query/queryProtocolSyndromeSpecialList")
    @ApiOperation(value = "个人信息量表查询", httpMethod = "POST")
    Result<List<String>> queryProtocolSyndromeSpecialList();

    @GetMapping("/query/queryProtocolSyndromeRedisKey")
    @ApiOperation(value = "个人信息量表查询", httpMethod = "GET")
    Result<Boolean> queryProtocolSyndromeRedisKey(@RequestParam("scaleId") Long scaleId, @RequestParam("patientId") Long patientId);

    @GetMapping("/query/queryProtocolSyndromeRedisKeyIsLock")
    @ApiOperation(value = "个人信息量表查询是否加锁", httpMethod = "GET")
    Result<Boolean> queryProtocolSyndromeRedisKeyIsLock(@RequestParam("scaleId") Long scaleId, @RequestParam("patientId") Long patientId);

    @PostMapping("/query/setBuildInitRecordRedis")
    @ApiOperation(value = "个人信息量表缓存设置", httpMethod = "POST")
    Result<Void> setBuildInitRecordRedis(@RequestBody ActivityRecordInitRedisDTO activityRecordInitRedisDTO);
}
