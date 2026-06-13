package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.vo.patient.PatientIdCardVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 蓝绿发布场景下,供服务间通过网关调用
 *
 * @author liuqiuyi
 * @date 2023/2/23 17:23
 */
@RestController
@RequestMapping("/inner/user/patient")
@Slf4j
public class InnerPatientController {
	@Resource
	private IPatientService patientService;

	@PostMapping("/selectByIdCardUnEncrypt")
	@ApiOperation("根据用户身份证号获取患者用户信息,身份证号不加密,移动医保支付需要")
	@ApiImplicitParam(paramType = "query", name = "idCard", value = "身份证号", dataType = "String")
	public Result<PatientIdCardVO> selectByIdCardUnEncrypt(@RequestBody RouteCallbackRequest<String> routeCallbackRequest) {
		return patientService.selectByIdCardUnEncrypt(routeCallbackRequest.getRequest());
	}
}
