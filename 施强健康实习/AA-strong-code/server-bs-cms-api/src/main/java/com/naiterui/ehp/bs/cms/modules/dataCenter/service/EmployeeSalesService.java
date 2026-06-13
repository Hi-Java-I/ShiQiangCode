package com.naiterui.ehp.bs.cms.modules.dataCenter.service;


import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.EmployeeSalesExcelDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.SalesHomeDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmploySalesHomeVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.EmployeeSalesQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.RegionAccountLinkVO;
import com.naiterui.ehp.bs.cms.modules.maintain.vo.CmsCityVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface EmployeeSalesService {

    /**
     * 分页获取员工销售数据
     * @param employeeSalesQueryVO
     */
    PageVO<EmployeeSalesExcelDTO> queryPage(EmployeeSalesQueryVO employeeSalesQueryVO) throws BusinessException;

    /**
     * 导出销售数据
     * @param employeeSalesQueryVO
     * @param request
     * @param response
     */
    void export(EmployeeSalesQueryVO employeeSalesQueryVO, HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 获取省市
     */
    List<CmsCityVO> getCity();
    /**
     * 大区账号和大区关联
     * @param list
     */
    void regionAccountLink(List<RegionAccountLinkVO> list) throws BusinessException;

    /**
     * 获取员工销售首页数据
     * @param pageParamsVO
     * @param employSalesHomeVO
     */
    List<SalesHomeDTO> home(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO) throws BusinessException;

    /**
     * 员工销售首页导出
     * @param pageParamsVO
     * @param employSalesHomeVO
     * @param request
     * @param response
     */
    void homeExport(PageParamsVO pageParamsVO, EmploySalesHomeVO employSalesHomeVO,HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 每月1号医生销售数据统计Excel
     * @param thisMonthFirstDay
     * @param product 生产环境开关：1-开，其它值-关
     */
    void numberOneSalesEmail(String thisMonthFirstDay, Integer product) throws Exception;

    void updateInfo();

    /**
     * 定时任务同步CRM离职员工状态
     */
    void updateUserInfo();

    void updateDoctorAssistantInfo(Integer updateFlag, String erpIds);

    void exportDoctorBankCard(HttpServletResponse response) throws BusinessException, IOException;
}
