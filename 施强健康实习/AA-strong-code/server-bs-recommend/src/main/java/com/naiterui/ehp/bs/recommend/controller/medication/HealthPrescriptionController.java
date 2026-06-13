package com.naiterui.ehp.bs.recommend.controller.medication;

import com.drstrong.health.common.model.CommonResponse;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.recommend.dto.PrescriptionDTO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetaiNewlVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionParam;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Api(tags = Tags.HEALTH_PRESCRIPTION)
@RestController
@RequestMapping("/health/prescription")
public class HealthPrescriptionController {

	@Autowired
	private IHealthPrescriptionService healthPrescriptionService;

	@ApiOperation("健康辅助方初始化")
    @PostMapping("/init")
    public ResponseVO<HealthPrescriptionDetailVO> init(@RequestParam Long doctorId, @RequestParam Long patientId) throws BusinessException {
		return PublicService.returnResponseVO(healthPrescriptionService.init(doctorId, patientId));
	}
	
	@ApiOperation("开健康辅助方")
    @PostMapping("/save")
	@Deprecated
    public ResponseVO<DrHealthPrescription> save(@RequestBody HealthPrescriptionParam param) throws BusinessException {
		log.info("开健康辅助方：param={}", param);
		return PublicService.returnResponseVO(healthPrescriptionService.save(param));
	}

	@ApiOperation("健康辅助方详情")
	@ApiImplicitParams({
    	@ApiImplicitParam(name = "prescriptionId", value = "健康辅助方ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/detail")
    public ResponseVO<HealthPrescriptionDetailVO> detail(@RequestParam Long prescriptionId) throws BusinessException {
        return PublicService.returnResponseVO(healthPrescriptionService.getDetail(prescriptionId));
    }

	@ApiOperation("健康辅助方详情(新)")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "prescriptionId", value = "健康辅助方ID", required = true, dataType = "long", paramType = "query")
	})
	@GetMapping("/detail/new")
	public ResponseVO<HealthPrescriptionDetaiNewlVO> newDetail(@RequestParam Long prescriptionId) throws BusinessException {
		return PublicService.returnResponseVO(healthPrescriptionService.getNewDetail(prescriptionId));
	}


	/**
	 * 健康辅助方列表
	 */
	@ApiOperation(value = "健康辅助方列表", notes = "获取未购或者已购的健康辅助方列表")
	@ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "pageSize", value = "页大小", required = true, dataType = "integer", paramType = "query")})
	@GetMapping("myHealthPrescriptionList")
	public ResponseVO<PageVO<HealthPrescriptionProductVO>> getUnpaidHealthPrescriptionList( @RequestParam Boolean isBought,
																							@RequestParam Long patientId,
																							@RequestParam Integer pageNum,
																							@RequestParam Integer pageSize) throws BusinessException {
		log.info("[myHealthPrescriptionList] isBought:{}, patientId:{}, pageNum:{}, pageSize:{}", isBought, patientId, pageNum, pageSize);
		return PublicService.returnResponseVO(healthPrescriptionService.getMyHealthPrescription(patientId, isBought, pageNum, pageSize));
	}

	/**
	 * 健康辅助方列表
	 * new
	 * */
	@ApiOperation(value = "健康辅助方列表", notes = "获取未购或者已购的健康辅助方列表")
	@GetMapping("/health/aid/List")
	public CommonResponse<PageVO<HealthPrescriptionProductVO>> getHealthPrescriptionListByPatientAndDoctor(@NonNull PrescriptionDTO prescriptionDTO,
																										   PageParamVO pageParamVO) throws BusinessException {
		log.info("[myHealthPrescriptionList] prescriptionDTO:{}, pageParamVO:{}", prescriptionDTO, pageParamVO);
		return CommonResponse.success(healthPrescriptionService.getHealthPrescriptionListByPatientAndDoctor(prescriptionDTO, pageParamVO));
	}
}
