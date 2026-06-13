package com.naiterui.ehp.bs.cms.modules.maintain.controller;

import com.drstrong.health.cooperation.hospital.analyse.dto.HospitalIdNameDTO;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.maintain.service.IUnitService;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 医院管理远程接口
 * <p> 该 controller 主要提供远程接口,供其它服务进行调用</>
 *
 * @author liuqiuyi
 * @date 2022/4/1 10:45
 */
@Slf4j
@Validated
@RestController
@RequestMapping("unauth/unit")
public class UintRemoteController {

	@Autowired
	private IUnitService unitService;


	/**
	 * 根据名称模糊查询医院信息
	 *
	 * @author zxr
	 * @date 2022/4/1 10:52
	 */
	@GetMapping("/getExistUnitByConditionPagination")
	public ResponseEntity<PageVO<AllExistUnitVO>> getExistUnitByConditionPagination(@RequestParam(value = "hospitalName", defaultValue = "") String hospitalName,
																					@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
																					@RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
		log.info("所有已经存在的医院 body:{},{},{}", hospitalName, pageNo, pageSize);
		return ResponseEntity.ok(unitService.getExistUnitByConditionPagination(hospitalName, pageNo, pageSize));
	}

	/**
	 * 根据 id 集合,查询医院信息
	 *
	 * @author zxr
	 * @date 2022/4/1 10:48
	 */
	@PostMapping("/getUnitByIds")
	public ResponseEntity<List<AllExistUnitVO>> getHospitalByIds(@RequestBody List<Integer> unitIds) {
		log.info("invoke getHospitalByIds() params:{}", unitIds);
		return ResponseEntity.ok(unitService.getExistUnitsById(unitIds));
	}

	/**
	 * 通过Ids 获取医院名称
	 */
	@PostMapping("/get-by-ids")
	List<HospitalIdNameDTO> getHospitalNameByIds(@RequestBody List<Long> ids){
		return unitService.getHospitalNameByIds(ids);
	}
}
