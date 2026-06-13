package com.naiterui.ehp.bs.cms.modules.inner.controller;

import cn.strong.common.base.Result;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bp.bo.hospital.HospitalVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.maintain.request.HospitalQuery;
import com.naiterui.ehp.bs.cms.modules.maintain.service.IUnitService;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.AllExistUnitVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.ModifyUnitVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/7 11:13
 */
@Slf4j
@Validated
@Api(tags = "医院管理")
@RestController
@RequestMapping("/inner/maintain/unit")
public class InnerUintController {

    @Autowired
    private IUnitService unitService;

    @GetMapping("/getCity")
    @ApiOperation("获取所有省市区")
    public ResponseVO<List<CmsCityVO>> getCity() {
        return PublicService.returnResponseVO(unitService.getCity());
    }

    @PostMapping("/pageExistUnitByName")
    @ApiOperation("根据名字分页获取医院")
    public ResponseVO<PageResult<AllExistUnitVO>> pageExistUnitByName(@RequestBody HospitalQuery hospitalQuery) {
        return PublicService.returnResponseVO(unitService.pageExistUnitByName(hospitalQuery));
    }

    @PostMapping("/modifyUnit")
    @ApiOperation("修改或新增医院")
    public ResponseVO<Result> modifyUnit(@RequestBody ModifyUnitVO modifyUnitVO) {
        log.info("修改或新增医院 body:{}", modifyUnitVO);
        return unitService.saveOrUpdateUnit(modifyUnitVO);
    }


    @GetMapping("/getUnitById")
    @ApiModelProperty("查询管理合作医院")
    public ResponseVO<AllExistUnitVO> getHospitalById(@RequestParam(value = "unitId") Integer unitId) {
        return PublicService.returnResponseVO(unitService.getExistUnitById(unitId));
    }
}
