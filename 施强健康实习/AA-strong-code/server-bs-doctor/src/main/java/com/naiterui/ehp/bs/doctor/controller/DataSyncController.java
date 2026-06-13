package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.doctor.service.PatientLastDiagnosisService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 数据修复controller
 *
 * @author liuqiuyi
 * @date 2025/7/3 20:20
 */
@RestController
@RequestMapping("/data-sync")
public class DataSyncController {

    @Resource
    PatientLastDiagnosisService patientLastDiagnosisService;

    /**
     * 数据修复接口，从redis中获取内容，存储到数据库中
     *
     * @author liuqiuyi
     * @date 2025/7/3 19:49
     */
    @Deprecated
    @GetMapping("/getRedisInfoToSaveDb")
    public Result<Void> getRedisInfoToSaveDb(@RequestParam(value = "doctorId", required = false) Long doctorId,
                                             @RequestParam(value = "setExpire", defaultValue = "0", required = false) Integer setExpire) {
        patientLastDiagnosisService.diagnosisRedisInfoToSaveDb(doctorId, setExpire);
        return Result.success();
    }
}
