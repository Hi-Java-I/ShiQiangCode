package com.naiterui.ehp.bs.cms.modules.maintain.controller;

import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.maintain.service.IUnitService;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ModifyUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.SimpleUnitVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <pre>
 * 报表相关接口
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/4/21 下午6:06
 * @since 1.0.0
 */
@Slf4j
@Validated
@Api(tags = "医院管理")
@RestController
@RequestMapping("maintain/unit")
public class  UintController {

    @Autowired
    private IUnitService unitService;

    @SysLog("所有已经存在的医院")
    @GetMapping("/getAllExistUnit")
    @ApiOperation("所有已经存在的医院")
    @PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    public ResponseEntity<PageVO<AllExistUnitVO>> getAllExistUnit(PageParamsVO pageParamsVO) {
        log.info("所有已经存在的医院 body:{}", pageParamsVO);
        return ResponseEntity.ok(unitService.getAllExistUnit(pageParamsVO));
    }

    @SysLog("获取所有省市区")
    @GetMapping("/getCity")
    @ApiOperation("获取所有省市区")
    public ResponseEntity<List<CmsCityVO>> getCity() {
        return ResponseEntity.ok(unitService.getCity());
    }

    @SysLog("根据名字获取医院")
    @GetMapping("/getExistUnitByCondition")
    @ApiOperation("根据名字获取医院")
    @PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    public ResponseEntity<List<AllExistUnitVO>> getExistUnitByCondition(String name) {
        log.info("所有已经存在的医院 body:{}", name);
        return ResponseEntity.ok(unitService.getExistUnitByCondition(name));
    }

    @SysLog("根据名字获取医院简单信息")
    @GetMapping("/getSimpleExistUnitByCondition")
    @ApiOperation("根据名字获取医院简单信息")
    public ResponseEntity<List<SimpleUnitVO>> getSimpleExistUnitByCondition(@RequestParam(name = "name", required = false) String name) {
        return ResponseEntity.ok(unitService.getSimpleExistUnitByCondition(name));
    }

    @SysLog("修改医院")
    @PostMapping("/modifyUnit")
    @ApiOperation("修改医院")
    @PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    public ResponseEntity modifyUnit(@RequestBody ModifyUnitVO modifyUnitVO) throws BusinessException {
        log.info("所有已经存在的医院 body:{}", modifyUnitVO);
        unitService.modifyUnit(modifyUnitVO);
        return ResponseEntity.ok();
    }


    @SysLog("查询合作医院")
    @GetMapping("/getUnitById")
    @ApiModelProperty("查询管理合作医院")
    public ResponseEntity<AllExistUnitVO> getHospitalById(@RequestParam(value = "unitId") Integer unitId) {
        return ResponseEntity.ok(unitService.getExistUnitById(unitId));
    }

    @SysLog("根据号源来源获取医院简单信息")
    @GetMapping("/getSimpleUnitBySourceType")
    @ApiOperation("根据号源来源获取医院简单信息")
    public ResponseEntity<List<SimpleUnitVO>> getSimpleUnitBySourceType(@RequestParam(name = "sourceType") Integer sourceType) {
        return ResponseEntity.ok(unitService.getSimpleUnitBySourceType(sourceType));
    }
}
