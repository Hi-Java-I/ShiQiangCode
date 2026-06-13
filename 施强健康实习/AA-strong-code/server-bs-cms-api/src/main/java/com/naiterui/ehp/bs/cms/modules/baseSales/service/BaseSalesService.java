package com.naiterui.ehp.bs.cms.modules.baseSales.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.baseSales.entity.BaseSalesImportEntity;
import com.naiterui.ehp.bs.cms.modules.baseSales.request.*;
import com.naiterui.ehp.bs.cms.modules.baseSales.vo.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author liping
 * @since 2023/2/6
 */
public interface BaseSalesService extends IService<BaseSalesImportEntity> {

    /**
     * 个人/部门负责人基础销售额-查询月份锁定状态
     *
     * @param dateStr
     * @param salesType
     * @return
     */
    String queryDateLockStatus(String dateStr, Integer salesType);

    /**
     * 个人基础销售额-校验导入文件
     *
     * @param file
     * @return
     * @throws BusinessException
     */
    List<CheckBaseSalesVO> checkPersonalBaseSalesExcel(MultipartFile file) throws BusinessException;

    /**
     * 个人基础销售额-导入
     *
     * @param request
     * @throws BusinessException
     */
    void importPersonalBaseSalesExcel(ImportBaseSalesExcelRequest request) throws BusinessException;

    /**
     * 个人基础销售额-查询
     *
     * @param request
     * @return
     */
    PageResult<BaseSalesVO> queryPersonalBaseSales(QueryPersonalBaseSalesRequest request);

    /**
     * 个人基础销售额-查询变更记录
     *
     * @param request
     * @return
     */
    PageResult<ChangeRecordVO> queryPersonalBaseSalesChangeRecord(QueryPersonalBaseSalesChangeRecordRequest request);

    /**
     * 个人基础销售额-导出
     *
     * @param exportRequest
     * @param request
     * @param response
     * @throws Exception
     */
    void exportPersonalBaseSales(ExportPersonalBaseSalesRequest exportRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 个人基础销售额-变更记录导出
     *
     * @param queryRequest
     * @param request
     * @param response
     */
    void exportPersonalBaseSalesChangeRecord(ExportPersonalBaseSalesChangeRecordRequest queryRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 部门负责人基础销售额-校验导入文件
     *
     * @param file
     * @return
     * @throws BusinessException
     */
    List<CheckBaseSalesVO> checkLeaderBaseSalesExcel(MultipartFile file) throws BusinessException;

    /**
     * 部门负责人基础销售额-导入
     *
     * @param request
     * @throws BusinessException
     */
    void importLeaderBaseSalesExcel(ImportBaseSalesExcelRequest request) throws BusinessException;

    /**
     * 部门负责人基础销售额-查询
     *
     * @param request
     * @return
     */
    PageResult<BaseSalesVO> queryLeaderBaseSales(QueryLeaderBaseSalesRequest request);

    /**
     * 部门负责人基础销售额-查询变更记录
     *
     * @param request
     * @return
     */
    PageResult<ChangeRecordVO> queryLeaderBaseSalesChangeRecord(QueryLeaderBaseSalesChangeRecordRequest request);

    /**
     * 部门负责人基础销售额-导出
     *
     * @param exportRequest
     * @param request
     * @param response
     */
    void exportLeaderBaseSales(ExportLeaderBaseSalesRequest exportRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 部门负责人基础销售额-变更记录导出
     *
     * @param queryRequest
     * @param request
     * @param response
     */
    void exportLeaderBaseSalesChangeRecord(ExportLeaderBaseSalesChangeRecordRequest queryRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;

}
