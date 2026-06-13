package com.naiterui.ehp.bs.emr.controller.adassistant;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.bo.emr.ScreenPatientBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.emr.service.IPatientCaseService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author liping
 * @since 2022/8/17
 */
@Slf4j
@Api(tags = "销售端服务接口")
@RestController
@RequestMapping("/ad-assistant")
public class AdAssistantController {

    @Autowired
    private IPatientCaseService patientCaseService;

    @ApiOperation(value = "筛选符合诊断条件的患者id")
    @PostMapping("/record/screenPatientId")
    public Result<List<Long>> screenPatientIdList(@RequestBody ScreenPatientBO bo) {
        log.info("入参信息bo：{}", bo);
        List<Long> returnList = patientCaseService.screenPatientIdList(bo);
        return Result.success(returnList);
    }

    @ApiOperation(value = "查询患者的所有诊断")
    @GetMapping("/record/getAllDiagnosisByPatientIdAndDoctorId")
    public Result<String> getAllDiagnosisByPatientIdAndDoctorId(@RequestParam("patientId") Long patientId,
                                                                @RequestParam("doctorId") Long doctorId,
                                                                @RequestParam(name = "patientProfileId", required = false) Long patientProfileId) throws BusinessException {
        log.info("入参信息patientId,doctorId：{},{}", patientId, doctorId);
        String diagnosisNames = patientCaseService.getAllDiagnosisByPatientIdAndDoctorId(patientId, doctorId, patientProfileId);
        return Result.success(diagnosisNames);
    }

}
