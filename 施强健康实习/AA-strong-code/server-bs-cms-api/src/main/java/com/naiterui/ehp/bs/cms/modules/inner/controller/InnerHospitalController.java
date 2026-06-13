package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.modules.hospital.service.HospitalService;
import com.naiterui.ehp.bs.cms.modules.hospital.vo.HospitalSourceVo;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/4/24 17:30
 */
@RequestMapping("inner/hospital")
@RestController
public class InnerHospitalController {

    @Resource
    HospitalService hospitalService;

    @GetMapping("/get/id")
    public ResponseVO<HospitalVO> queryById(Long id) {
        return PublicService.returnResponseVO(hospitalService.queryById(id));
    }

    @PostMapping("/list/id")
    public ResponseVO<List<HospitalVO>> listByIds(@RequestBody Set<Long> ids) {
        return PublicService.returnResponseVO(hospitalService.listHospitalByIds(ids));
    }

    @GetMapping("/NumSource/detail")
    public ResponseVO<HospitalSourceVo> queryByHospitalId(@RequestParam("id") Long id) {
        return PublicService.returnResponseVO(hospitalService.queryByHospitalId(id));
    }

    @GetMapping("/list/config")
    public Result<List<HospitalVO>> queryHospitalConfigByIdsAndType(@RequestParam("ids") Set<Long> ids, @RequestParam("type") String type) {
        return Result.success(hospitalService.queryHospitalConfigByIdsAndType(ids, type));
    }
}
