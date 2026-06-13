package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.PatientPersionDoctorFacade;
import com.drstrong.health.user.service.doctor.IPatientPersonalDoctorService;
import com.drstrong.health.user.vo.patientpersiondoctor.PatientPersonDoctorVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author: wuheng
 * @decription:
 * @date: 2025/8/14 17:01
 */
@RestController
@RequestMapping("/user/patientPersonDoctor")
public class PatientPersionDoctorController implements PatientPersionDoctorFacade {

    @Resource
    private IPatientPersonalDoctorService patientPersonalDoctorService;


    @Override
    @GetMapping("/queryPatientPersonDoctorList")
    public Result<List<PatientPersonDoctorVO>> queryPatientPersonAuthList(Long ucPatientId, Long ucDoctorId) {
        return Result.success(patientPersonalDoctorService.queryPatientPersonAuthList(ucPatientId, ucDoctorId));
    }
}
