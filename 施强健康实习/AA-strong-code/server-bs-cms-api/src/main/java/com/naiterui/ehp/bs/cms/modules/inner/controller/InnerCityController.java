package com.naiterui.ehp.bs.cms.modules.inner.controller;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.city.vo.SkuProhibitAreaVO;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import com.naiterui.ehp.bs.cms.modules.user.service.IDoctorService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2023/4/24 17:30
 */
@RequestMapping("/inner/city")
@RestController
public class InnerCityController {

    @Resource
    ICityService cityService;

    @Resource
    IDoctorService doctorService;

    @GetMapping("/parent/list")
    public ResponseVO<List<CityVO>> queryParentList(Long id, Integer type) {
        return PublicService.returnResponseVO(cityService.queryParentList(id, type));
    }

    /**
     * 列表
     */
    @GetMapping("/skuProhibitArea/list")
    public ResponseEntity<List<SkuProhibitAreaVO>> list(@RequestParam("type") Integer type) {
        return ResponseEntity.ok(cityService.findCityByType(type));
    }


    @GetMapping("/handleDepartmentId")
    public Set<Long> handleDepartmentId(@RequestParam("departmentId") Long departmentId) {
        return doctorService.handleDepartmentId(departmentId);
    }

    @GetMapping("/handleCityId")
    public Set<Long> handleCityId(@RequestParam("cityId") Long cityId) {
        return doctorService.handleCityId(cityId);
    }
}
