package com.naiterui.ehp.bs.recommend.controller.v2.medication;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.constant.PrescriptionEventRecordConstant;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.service.IHealthPrescriptionService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionParam;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionProductVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionResultVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@Slf4j
@Api(tags = Tags.HEALTH_PRESCRIPTION)
@RestController
@RequestMapping("recommend/health")
public class HealthPrescriptionControllerV2 {

	@Autowired
	private IHealthPrescriptionService healthPrescriptionService;

	/**
	 * new
	 * @param prescriptionId
	 * @return
	 * @throws BusinessException
	 */
	@ApiOperation("健康辅助方详情")
	@ApiImplicitParams({
    	@ApiImplicitParam(name = "prescriptionId", value = "健康辅助方ID", required = true, dataType = "long", paramType = "query")
    })
    @GetMapping("/detail")
    public ResponseVO<HealthPrescriptionDetailVO> detail(@RequestParam Long prescriptionId) throws BusinessException {
        return PublicService.returnResponseVO(healthPrescriptionService.getDetail(prescriptionId));
    }


	/**
	 * new
	 * 健康辅助方列表
	 */
	@ApiOperation(value = "健康辅助方列表", notes = "获取未购或者已购的健康辅助方列表")
	@ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "isBought", value = "查询类型 0-未购买 1-已购买 2-已失效", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "pageNum", value = "页码", required = true, dataType = "integer", paramType = "query"),
			@ApiImplicitParam(name = "pageSize", value = "页大小", required = true, dataType = "integer", paramType = "query")
	})
	@GetMapping("list")
	public ResponseVO<PageVO<HealthPrescriptionProductVO>> healthPrescriptionList( @RequestParam Integer isBought,
																							@RequestParam Integer pageNum,
																							@RequestParam Integer pageSize) {
		//用户中心 患者id
		Long ucPatientId = UserUtil.getUserId();
		log.info("[myHealthPrescriptionList] isBought:{}, patientId:{}, pageNum:{}, pageSize:{}", isBought, ucPatientId, pageNum, pageSize);
		return PublicService.returnResponseVO(healthPrescriptionService.getMyHealthPrescriptionByUserCenter(ucPatientId, isBought, pageNum, pageSize));
	}


	@ApiOperation("健康辅助方初始化")
	@PostMapping("/init")
	public ResponseVO<HealthPrescriptionDetailVO> init(@RequestParam Long doctorId, @RequestParam Long patientId) throws BusinessException {
		return PublicService.returnResponseVO(healthPrescriptionService.initByUserCenter(doctorId, patientId));
	}

	@ApiOperation("开健康辅助方 【已弃用】")
	@PostMapping("/save")
	@Deprecated
	public ResponseVO<DrHealthPrescription> save(@RequestBody HealthPrescriptionParam param) throws BusinessException {
		log.info("开健康辅助方：param={}", param);
		return PublicService.returnResponseVO(healthPrescriptionService.saveByUserCenter(param));
	}


	@ApiOperation("【健康商城】开健康辅助方")
	@PostMapping("/mall/save")
	public ResponseVO<List<HealthPrescriptionResultVO>> saveMall(@RequestBody HealthPrescriptionParam param) throws BusinessException {
		log.info("开健康辅助方：param={}", JSONUtil.toJsonStr(param));
		param.setHealthPreEntrance(PrescriptionEventRecordConstant.SINGLE_HEALTH_PRE_ENTRANCE);
		return PublicService.returnResponseVO(healthPrescriptionService.saveByMall(param));
	}

	@ApiOperation("【健康商城】健康辅助方联合处方数据初始化")
	@PostMapping("/mall/initHealthPrescriptionData")
	@Deprecated
	public Result<Void> initHealthPrescriptionData(@RequestBody HealthPrescriptionParam param) {
		healthPrescriptionService.initHealthPrescriptionData(param);
		return Result.success();
	}

}
