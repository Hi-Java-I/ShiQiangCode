package com.naiterui.ehp.bs.cms.modules.dataCenter.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSaleHistoryDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.dto.ProductSalesDTO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesHistoryQueryVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.vo.ProductSalesQueryVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * @Auther: lw
 * @Date: 2020/5/29
 * @Description:
 */
public interface ProductSalesService {
    /**
     * 查询产品销售数据
     * @param query
     */
    ProductSalesDTO queryPage(ProductSalesQueryVO query) throws BusinessException;

    /**
     * 导出产品销售数据
     * @param query
     * @param request
     * @param response
     */
    void export(ProductSalesQueryVO query, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    /**
     * 药品历史价格
     * params query
     * @throws IOException
     */
    ProductSaleHistoryDTO historyPrice(NewPageParamsVO pageParamsVO,ProductSalesHistoryQueryVO query) throws IOException;
}