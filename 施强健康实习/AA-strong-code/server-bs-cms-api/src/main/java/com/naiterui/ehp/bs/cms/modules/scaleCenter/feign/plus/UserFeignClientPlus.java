package com.naiterui.ehp.bs.cms.modules.scaleCenter.feign.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.scaleCenter.*;
import com.drstrong.health.user.api.ScaleCenterFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/11/3 15:14
 * @ClassName: UserFeignClientPlus
 * @Description : user服务FeignClientPlus
 */
@Component
@Slf4j
public class UserFeignClientPlus {

    @Resource
    private ScaleCenterFacade scaleCenterFacade;

    public void importScaleCenterTemplateExcel(List<ImportScaleCenterTemplateVO> importScaleCenterTemplateVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterTemplateVOList)) {
            return;
        }
        try {
            log.info("导入量表模板数据 importScaleCenterTemplateVOList:{}", importScaleCenterTemplateVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterTemplateExcel(importScaleCenterTemplateVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表模板数据错误 importScaleCenterTemplateVOList:{}", importScaleCenterTemplateVOList);
            }
        } catch (Exception e) {
            log.error("导入量表模板数据报错:", e);
        }
    }

    public void importScaleCenterExcel(List<ImportScaleCenterVO> importScaleCenterVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterVOList)) {
            return;
        }
        try {
            log.info("导入量表中心数据 importScaleCenterTemplateVOList:{}", importScaleCenterVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterExcel(importScaleCenterVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表中心数据错误 importScaleCenterTemplateVOList:{}", importScaleCenterVOList);
            }
        } catch (Exception e) {
            log.error("导入量表中心数据报错 e:", e);
        }
    }

    public void importScaleCenterCategoryExcel(List<ImportScaleCenterCategoryVO> importScaleCenterCategoryVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterCategoryVOList)) {
            return;
        }
        try {
            log.info("导入量表中心关联分类数据 importScaleCenterCategoryVOList:{}", importScaleCenterCategoryVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterCategoryExcel(importScaleCenterCategoryVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表中心关联分类数据错误 importScaleCenterCategoryVOList:{}", importScaleCenterCategoryVOList);
            }
        } catch (Exception e) {
            log.error("导入量表中心关联分类数据报错 e:", e);
        }
    }

    public void importScaleCenterDepartmentExcel(List<ImportScaleCenterDepartmentVO> importScaleCenterDepartmentVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterDepartmentVOList)) {
            return;
        }
        try {
            log.info("导入量表中心关联科室数据 importScaleCenterDepartmentVOList:{}", importScaleCenterDepartmentVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterDepartmentExcel(importScaleCenterDepartmentVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表中心关联科室数据错误 importScaleCenterDepartmentVOList:{}", importScaleCenterDepartmentVOList);
            }
        } catch (Exception e) {
            log.error("导入量表中心关联科室数据报错 e:", e);
        }
    }

    public void importScaleCenterPushDrugExcel(List<ImportScaleCenterPushDrugVO> importScaleCenterPushDrugVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterPushDrugVOList)) {
            return;
        }
        try {
            log.info("导入量表中心关联推药数据上传的Excel文件解析数据为 importScaleCenterPushDrugVOList:{}", importScaleCenterPushDrugVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterPushDrugExcel(importScaleCenterPushDrugVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表中心关联推药数据上传的Excel文件解析数据错误 importScaleCenterPushDrugVOList:{}", importScaleCenterPushDrugVOList);
            }
        } catch (Exception e) {
            log.error("导入量表中心关联推药数据上传的Excel文件解析数据报错 e:", e);
        }
    }

    public void importScaleCenterDrugSettingExcel(List<ImportScaleCenterDrugSettingVO> importScaleCenterDrugSettingVOList) {
        if (CollectionUtil.isEmpty(importScaleCenterDrugSettingVOList)) {
            return;
        }
        try {
            log.info("导入量表中心关联推药数据上传的Excel文件解析数据为 importScaleCenterDrugSettingVOList:{}", importScaleCenterDrugSettingVOList);
            Result<Void> result = scaleCenterFacade.importScaleCenterDrugSettingExcel(importScaleCenterDrugSettingVOList);
            if (ObjectUtil.isNull(result) || !result.isSuccess()) {
                log.error("导入量表中心关联推药数据上传的Excel文件解析数据错误 importScaleCenterDrugSettingVOList:{}", importScaleCenterDrugSettingVOList);
            }
        } catch (Exception e) {
            log.error("导入量表中心关联推药数据上传的Excel文件解析数据报错 e:", e);
        }
    }
}
