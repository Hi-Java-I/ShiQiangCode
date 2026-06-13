package com.naiterui.ehp.bs.cms.modules.scaleCenter.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.excel.EasyExcel;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.combination.feign.plus.RecommendFeignPlus;
import com.naiterui.ehp.bs.cms.modules.scaleCenter.feign.plus.UserFeignClientPlus;
import com.naiterui.ehp.bs.cms.modules.scaleCenter.service.IScaleCenterService;
import com.naiterui.ehp.bs.cms.modules.scaleCenter.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.*;

/**
 * @Author Zan
 * @Create 2025/11/3 11:24
 * @ClassName: ScaleCenterServiceImpl
 * @Description : 健康量表中心ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterServiceImpl implements IScaleCenterService {

    @Resource
    private UserFeignClientPlus userFeignClientPlus;

    @Override
    public void importScaleCenterTemplateExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterTemplateExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterTemplateExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心模板上传的Excel文件解析数据为 list.size:{}", list.size());
        // 保存对应的数据
        List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList = BeanUtil.copyToList(list, ImportScaleCenterTemplateVO.class);
        userFeignClientPlus.importScaleCenterTemplateExcel(importScaleCenterTemplateVOList);
    }

    @Override
    public void importScaleCenterExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心模板上传的Excel文件解析数据为 list.size:{}", list.size());
        // 保存对应的数据
        List<ImportScaleCenterVO> importScaleCenterVOList = BeanUtil.copyToList(list, ImportScaleCenterVO.class);
        userFeignClientPlus.importScaleCenterExcel(importScaleCenterVOList);
    }

    @Override
    public void importScaleCenterCategoryExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterCategoryExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterCategoryExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心关联分类数据上传的Excel文件解析数据为 list.size:{}", list.size());
        List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList = BeanUtil.copyToList(list, ImportScaleCenterCategoryVO.class);
        userFeignClientPlus.importScaleCenterCategoryExcel(importScaleCenterCategoryVOList);
    }

    @Override
    public void importScaleCenterDepartmentExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterDepartmentExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterDepartmentExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心关联分类数据上传的Excel文件解析数据为 list.size:{}", list.size());
        List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList = BeanUtil.copyToList(list, ImportScaleCenterDepartmentVO.class);
        userFeignClientPlus.importScaleCenterDepartmentExcel(importScaleCenterDepartmentVOList);
    }

    @Override
    public void importScaleCenterPushDrugExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterPushDrugExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterPushDrugExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心关联推药数据上传的Excel文件解析数据为 list.size:{}", list.size());
        List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList = BeanUtil.copyToList(list, ImportScaleCenterPushDrugVO.class);
        userFeignClientPlus.importScaleCenterPushDrugExcel(importScaleCenterPushDrugVOList);
    }

    @Override
    public void importScaleCenterDrugSettingExcel(MultipartFile file) throws BusinessException {
        List<ScaleCenterDrugSettingExcelVO> list;
        // 读取Excel
        try {
            list = EasyExcel.read(file.getInputStream()).head(ScaleCenterDrugSettingExcelVO.class).sheet().doReadSync();
        } catch (Exception e) {
            throw new BusinessException("请按模板填写", e);
        }
        if (list.isEmpty()) {
            throw new BusinessException("至少上传1条数据");
        }
        log.info("健康量表中心-导入量表中心关联推药数据上传的Excel文件解析数据为 list.size:{}", list.size());
        List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList = BeanUtil.copyToList(list, ImportScaleCenterDrugSettingVO.class);
        userFeignClientPlus.importScaleCenterDrugSettingExcel(importScaleCenterDrugSettingVOList);
    }
}
