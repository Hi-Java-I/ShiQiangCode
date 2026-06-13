package com.naiterui.ehp.bs.cms.modules.city.controller;


import com.drstrong.health.common.model.Result;
import com.google.common.collect.Lists;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.city.vo.DrHospitalVO;
import com.naiterui.ehp.bs.cms.modules.city.vo.SkuProhibitAreaVO;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.common.service.ICityService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.B2cCityVO;
import com.naiterui.ehp.bs.cms.modules.common.mapper.HospitalMapper;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


@Api(value = "省市区", tags = {"省市区相关接口"})
@RestController
@RequestMapping(value = "/cms/city")
@Slf4j
public class CityController {

    @Autowired
    private CityMapper cityMapper;

    @Autowired
    private HospitalMapper hospitalMapper;
    @Resource
    ICityService cityService;

    /**
     * 列表
     */
    @SysLog("省市列表")
    @ApiOperation(value = "省市列表")
    @GetMapping("/skuProhibitArea/list")
    public ResponseEntity<List<SkuProhibitAreaVO>> list(@RequestParam(value = "parentId", required = false) Long parentId, @RequestParam("type") Integer type) {
        return ResponseEntity.ok(cityMapper.findCityByType(parentId, type));
    }

    @SysLog("医生医院")
    @ApiOperation(value = "医生医院")
    @GetMapping("/drHospital/list")
    public ResponseEntity<List<DrHospitalVO>> drHospitalList(@RequestParam(value = "key", defaultValue = "") String key, @RequestParam(value = "id", required = false) Long id) {
        return ResponseEntity.ok(hospitalMapper.drHospitalList(key, id));
    }

    @SysLog("医生信息")
    @ApiOperation(value = "医生信息")
    @GetMapping("/doctor/list")
    public ResponseEntity<List<DoctorVO>> doctorList(@RequestParam(value = "key", defaultValue = "") String key, @RequestParam(value = "id", required = false) Long id) {
        return ResponseEntity.ok(hospitalMapper.doctorList(key, id));
    }

    @ApiOperation(value = "区域列表")
    @GetMapping("/area/list")
    public ResponseEntity<List<SkuProhibitAreaVO>> areaList() {
        List<SkuProhibitAreaVO> skuProhibitAreaVOList_type1 = cityMapper.findCityByType(null, 1);
        List<SkuProhibitAreaVO> skuProhibitAreaVOList_type2 = cityMapper.findCityByType(null, 2);
        List<SkuProhibitAreaVO> skuProhibitAreaVOList_type3 = cityMapper.findCityByType(null, 3);
        Map<Long, List<SkuProhibitAreaVO>> ParentIdAndSkuProhibitAreaVOMap_type2 = skuProhibitAreaVOList_type2.stream().collect(Collectors.groupingBy(SkuProhibitAreaVO::getParentId));
        Map<Long, List<SkuProhibitAreaVO>> ParentIdAndSkuProhibitAreaVOMap_type3 = skuProhibitAreaVOList_type3.stream().collect(Collectors.groupingBy(SkuProhibitAreaVO::getParentId));
        for (SkuProhibitAreaVO skuProhibitAreaVO : skuProhibitAreaVOList_type1) {
            skuProhibitAreaVO.setSkuProhibitAreaVOList(ParentIdAndSkuProhibitAreaVOMap_type2.get(skuProhibitAreaVO.getId()));
            for (SkuProhibitAreaVO prohibitAreaVO : skuProhibitAreaVO.getSkuProhibitAreaVOList()) {
                prohibitAreaVO.setSkuProhibitAreaVOList(ParentIdAndSkuProhibitAreaVOMap_type3.get(prohibitAreaVO.getId()));
            }
        }
        return ResponseEntity.ok(skuProhibitAreaVOList_type1);
    }

    /**
     * 省市区获取,以后统一使用该接口
     * <p>患者端的省市区查询的是 p_city,原有查询 cms_city 的地方尽快废弃,全部使用 p_city
     *
     * @author liuqiuyi
     * @date 2024/2/5 21:17
     */
    @GetMapping("/list-all")
    public Result<List<B2cCityVO>> list() {
        return Result.success(cityService.queryB2cCityList());
    }
}