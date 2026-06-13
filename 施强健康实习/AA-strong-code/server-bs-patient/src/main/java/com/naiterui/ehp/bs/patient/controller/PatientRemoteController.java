package com.naiterui.ehp.bs.patient.controller;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.service.IPatientService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 患者服务提供的远程接口
 *
 * @author liuqiuyi
 * @date 2022/4/15 10:08
 */
@RequestMapping("/unauth/remote/")
@RestController
public class PatientRemoteController {
	@Resource
	IPatientService patientService;

	/**
	 * 医生患者绑定的
	 *
	 * @author liuqiuyi
	 * @date 2022/4/15 10:12
	 */
	@GetMapping("/patient/bind/doctor")
	public String simpleBindDoctor(@RequestParam("ucPatientId") Long ucPatientId, @RequestParam("ucDoctorId") Long ucDoctorId) throws BusinessException {
		return patientService.simpleBindDoctor(ucPatientId, ucDoctorId);
	}
}
