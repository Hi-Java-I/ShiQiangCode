package com.naiterui.ehp.bs.cms.modules.scaleCenter.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author Zan
 * @Create 2025/11/3 11:24
 * @ClassName: IScaleCenterService
 * @Description : 健康量表中心Service
 */
public interface IScaleCenterService {

    /**
     * 健康量表中心-导入量表中心模板文件
     *
     * @param file
     */
    void importScaleCenterTemplateExcel(MultipartFile file) throws BusinessException;

    /**
     * 健康量表中心-导入量表中心文件
     *
     * @param file
     */
    void importScaleCenterExcel(MultipartFile file) throws BusinessException;

    /**
     * 健康量表中心-导入量表中心关联分类文件
     *
     * @param file
     */
    void importScaleCenterCategoryExcel(MultipartFile file) throws BusinessException;

    /**
     * 健康量表中心-导入量表中心关联科室文件
     *
     * @param file
     */
    void importScaleCenterDepartmentExcel(MultipartFile file) throws BusinessException;

    /**
     * 健康量表中心-导入量表中心关联推药文件
     *
     * @param file
     */
    void importScaleCenterPushDrugExcel(MultipartFile file) throws BusinessException;

    /**
     * 健康量表中心-导入量表中心关联推药设置文件
     *
     * @param file
     */
    void importScaleCenterDrugSettingExcel(MultipartFile file) throws BusinessException;
}
