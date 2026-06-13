package com.naiterui.ehp.bs.doctor.controller.openapi;

import cn.strong.common.base.Page;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.cooperation.hospital.model.request.doctor.DoctorListRequest;
import com.drstrong.health.cooperation.hospital.model.response.PageVO;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorHosDepResponse;
import com.drstrong.health.cooperation.hospital.model.response.doctor.DoctorListResponse;
import com.drstrong.health.cooperation.hospital.model.response.hospital.CooperativeHospitalDoctorInformationVO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bs.doctor.bo.AppletsDoctorQueryRequest;
import com.naiterui.ehp.bs.doctor.bo.QueryDoctorBO;
import com.naiterui.ehp.bs.doctor.domain.ConsultChargeRequest;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultChargeService;
import com.naiterui.ehp.bs.doctor.vo.CooperativeHospitalDoctorVo;
import com.naiterui.ehp.bs.doctor.vo.MessageConsultChargeVO;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * doctor 服务远程接口
 * <p> 该接口用于外部 feign 调用,不需要走网关鉴权 </>
 *
 * @author liuqiuyi
 * @date 2022/3/28 16:06
 */
@Slf4j
@Validated
@RequestMapping("unauth/doctor")
@RestController
public class DoctorRemoteController {
	@Resource
	private IDrMessageConsultChargeService drMessageConsultChargeService;

	@Resource
	private IDoctorService iDoctorService;


	/**
	 * 根据医生 id 和用户的 uid 查询医生的图文问诊费
	 *
	 * @param consultChargeRequest 请求入参
	 * @return 诊费消息
	 * @author liuqiuyi
	 * @date 2022/3/28 16:48
	 */
	@PostMapping("/get/consult/charge")
	public Result<List<MessageConsultChargeVO>> getMessageConsultChargeInfo(@RequestBody ConsultChargeRequest consultChargeRequest) {
		log.info("getMessageConsultChargeInfo 请求参数:{}", consultChargeRequest);
		return Result.success(drMessageConsultChargeService.getMessageConsultChargeInfo(consultChargeRequest.getDoctorIds(), consultChargeRequest.getPatientId()));
	}


	/**
	 * 根据queryDoctorBO搜索条件查询医生列表信息
	 * @param queryDoctorBO
	 * @return
	 */
	@PostMapping("/manage/doctor/get")
	public Result<List<CooperativeHospitalDoctorVo>> getDoctorByHospitalIdOrDepartmentId(@Valid @RequestBody QueryDoctorBO queryDoctorBO){
		log.info("getDoctorByHospitalIdOrDepartmentId 请求参数：{}",queryDoctorBO);
		return Result.success(iDoctorService.getDoctorByHospitalIdOrDepartmentId(queryDoctorBO.getDepartmentIdList(), queryDoctorBO.getHospitalId()));
	}


	/**
	 * 根据appletsDoctorQueryRequest 搜索条件 查询医生列表并分页
	 * @param appletsDoctorQueryRequest
	 * @return
	 */
	@PostMapping("query/doctor/hospitalId")
	public Result<Page<CooperativeHospitalDoctorVo>> getDoctorByAppletsDoctorQueryRequest(@Valid @RequestBody AppletsDoctorQueryRequest appletsDoctorQueryRequest){
		log.info("getDoctorByAppletsDoctorQueryRequest 请求参数：{}",appletsDoctorQueryRequest);
		return Result.success(iDoctorService.getDoctorByAppletsDoctorQueryRequest(appletsDoctorQueryRequest));
	}

	/**
	 * 分页条件查询医生列表
	 * @param request
	 * @return
	 */
	@ApiOperation("分页查询合作医院-医生列表查询")
	@PostMapping("/page")
	PageVO<DoctorListResponse> doctorPage(@RequestBody DoctorListRequest request){
		if (CollectionUtils.isEmpty(request.getHospitalDepartmentIdDTOList())){
			return new PageVO<>(new ArrayList<>(),0L,request.getPageSize(),request.getPageNo());
		}
		return iDoctorService.doctorPage(request);
	}

	/**
	 * 通过Ids 获取医生姓名
	 */
	@ApiOperation("通过Ids 获取医生姓名")
	@PostMapping("/get-by-ids")
	List<CooperativeHospitalDoctorInformationVO> getDocByIds(@RequestBody List<Long> ids){
		log.info("getDocByIds 请求参数：{}",ids);
		return iDoctorService.getDocByIds(ids);
	}

	/**
	 * 通过patientId获取关联医生信息
	 */
	@ApiOperation("通过patientId获取关联医生信息")
	@GetMapping("/get-by-patientId")
	List<DoctorHosDepResponse> getByPatientId(@RequestParam("patientId") Long patientId){
		log.info("getByPatientId 请求参数：{}",patientId);
		return iDoctorService.getByPatientId(patientId);
	}

	@ApiOperation("根据账户中心 id 获取医生信息")
	@GetMapping("/get/ucId")
	public Result<Doctor> getDoctorById(@RequestParam("ucDoctorId") Long ucDoctorId) {
		if (Objects.isNull(ucDoctorId)) {
			return Result.failed("ucDoctorId 不能为空!");
		}
		Doctor doctor = iDoctorService.getDoctorByUcId(ucDoctorId);
		if (Objects.isNull(doctor) || Objects.equals(doctor.getAccountStatus(), 1)) {
			return Result.failed("医生账号不存在或已经被禁用!");
		}
		return Result.success(doctor);
	}
}
