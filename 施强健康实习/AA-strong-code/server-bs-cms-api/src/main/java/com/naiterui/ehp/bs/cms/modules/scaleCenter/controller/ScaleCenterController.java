package com.naiterui.ehp.bs.cms.modules.scaleCenter.controller;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.scaleCenter.service.IScaleCenterService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;

/**
 * @Author Zan
 * @Create 2025/11/3 11:24
 * @ClassName: ScaleCenterController
 * @Description : 健康量表中心Controller
 */
@Slf4j
@Validated
@Api(tags = "健康量表中心")
@RestController
@RequestMapping("/cms/scale-center")
public class ScaleCenterController {

    @Resource
    private IScaleCenterService scaleCenterService;

    @PostMapping("/importScaleCenterTemplateExcel")
    @ApiOperation("健康量表中心-导入量表中心模板文件")
    public Result<Void> importScaleCenterTemplateExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterTemplateExcel(file);
        return Result.success();
    }

    @PostMapping("/importScaleCenterExcel")
    @ApiOperation("健康量表中心-导入量表中心数据文件")
    public Result<Void> importScaleCenterExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterExcel(file);
        return Result.success();
    }

    @PostMapping("/importScaleCenterCategoryExcel")
    @ApiOperation("健康量表中心—导入量表中心关联分类数据文件")
    public Result<Void> importScaleCenterCategoryExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterCategoryExcel(file);
        return Result.success();
    }

    @PostMapping("/importScaleCenterDepartmentExcel")
    @ApiOperation("健康量表中心—导入量表中心关联科室数据文件")
    public Result<Void> importScaleCenterDepartmentExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterDepartmentExcel(file);
        return Result.success();
    }

    @PostMapping("/importScaleCenterPushDrugExcel")
    @ApiOperation("健康量表中心—导入量表中心关联推药数据文件")
    public Result<Void> importScaleCenterPushDrugExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterPushDrugExcel(file);
        return Result.success();
    }

    @PostMapping("/importScaleCenterDrugSettingExcel")
    @ApiOperation("健康量表中心—导入量表中心关联推荐药品配置数据文件")
    public Result<Void> importScaleCenterDrugSettingExcel(@NotNull(message = "上传文件不能为null") MultipartFile file) throws BusinessException {
        scaleCenterService.importScaleCenterDrugSettingExcel(file);
        return Result.success();
    }
}
