package com.naiterui.ehp.bs.cms.modules.oms.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.NewPageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;

/**
 * @Auther: lw
 * @Date: 2020/10/15
 * @Description:
 */
public interface OrderDrugService {
    /**
     * 分页获取药品明细
     * @param pageParamsVO
     * @param order
     * @return
     */
    PageVO<OrderDrugVO> queryPage(PageParamsVO pageParamsVO, OrderDrugVO order) throws BusinessException;
    /**
     * 分页获取药品退货明细
     * @param pageParamsVO
     * @param order
     * @return
     */
    PageVO<ReturnOrderDrugVO> queryReturnPage(PageParamsVO pageParamsVO, OrderDrugVO order) throws BusinessException;

    /**
     *  分页获取退货药品明细
     * @param pageParamsVO
     * @param orderDrug
     * @param request
     * @param response
     * @throws IOException
     * @throws BusinessException
     */
    void exportReturnData(PageParamsVO pageParamsVO, OrderDrugVO orderDrug, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;
    /**
     * 分页获取药品明细
     * @param pageParamsVO
     * @param order
     * @return
     */
    void export(PageParamsVO pageParamsVO, OrderDrugVO order, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;

    PageVO<FeightIncomeVO> queryFreightIncome(PageParamsVO pageParamsVO, FeightParamVO feightIncome) throws BusinessException;

    PageVO<FeightRefundVO> queryFeightRefund(com.naiterui.ehp.bs.cms.common.vo.PageParamsVO pageParamsVO, FeightParamVO feightRefund) throws BusinessException;

    void exportFreightIncome(PageParamsVO pageParamsVO, FeightParamVO feightIncome, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;

    void exportFeightRefund(PageParamsVO pageParamsVO, FeightParamVO feightRefund, HttpServletRequest request, HttpServletResponse response) throws BusinessException, IOException;
}