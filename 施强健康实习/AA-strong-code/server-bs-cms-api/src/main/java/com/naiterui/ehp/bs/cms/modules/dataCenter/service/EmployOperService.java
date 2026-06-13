package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployConverExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployDailyExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployOperExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.OperHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployCoverVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperDailyVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployOperVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

/**
 * @Auther: lw
 * @Date: 2020/5/23
 * @Description:
 */
public interface EmployOperService {
    /**
     * 已经备案
     */
    int recordStatus = 2;

    /**
     * 同意备案
     */
    int agreeRecordStatus = 6;
    
    /**
     * 查询日常数据
     * @param query
     */
    PageVO<EmployDailyExcelDTO> queryDailyPage(EmployOperDailyVO query) throws BusinessException;

    /**
     * 导出日常数据
     * @param query
     * @param request
     * @param response
     */
    void exportDailyData(EmployOperDailyVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 查询运营数据
     * @param query
     */
    PageVO<EmployOperExcelDTO> queryOperPage(EmployOperVO query) throws BusinessException;

    /**
     * 导出运营数据
     * @param query
     * @param request
     * @param response
     */
    void exportOperList(EmployOperVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 查询转化率
     */
    PageVO<EmployConverExcelDTO> queryConverPage(EmployCoverVO query);

    /**
     * 导出转化率数据
     * @param query
     * @param request
     * @param response
     * @return
     */
    void exportConverList(EmployCoverVO query, HttpServletRequest request, HttpServletResponse response) throws IOException;

    /**
     * 运营首页数据
     * @param pageParamsVO
     * @param employHomeOperVO
     */
    List<OperHomeDTO> home(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO) throws BusinessException;

    /**
     * 导出运营首页数据
     * @param pageParamsVO
     * @param employHomeOperVO
     */
    void homeExport(PageParamsVO pageParamsVO, EmployOperHomeVO employHomeOperVO,HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;
}
