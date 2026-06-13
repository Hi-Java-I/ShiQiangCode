package com.naiterui.ehp.bs.cms.modules.wms.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.wms.params.OrderProductParams;
import com.naiterui.ehp.bs.cms.modules.wms.vo.OrderProductVO;
import com.naiterui.ehp.bs.cms.modules.wms.vo.ReturnOrderProductVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public interface OrderProductService {
    /**
     * 分页获取药品明细
     * @param pageParamsVO
     * @param order
     * @return
     */
    PageVO<OrderProductVO> queryPage(PageParamsVO pageParamsVO, OrderProductParams order) throws BusinessException;

    /**
     * 分页获取药品退款明细
     * @param pageParamsVO
     * @param order
     * @return
     */
    PageVO<ReturnOrderProductVO> queryReturnPage(PageParamsVO pageParamsVO, OrderProductParams order) throws BusinessException;

    /**
     * 商品购买明细导出
     * @param pageParamsVO
     * @param orderProductParams
     * @param request
     * @param response
     */
    void export(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception;

    /**
     * 商品退款明细导出
     * @param pageParamsVO
     * @param orderProductParams
     * @param request
     * @param response
     */
    void exportReturnData(PageParamsVO pageParamsVO, OrderProductParams orderProductParams, HttpServletRequest request, HttpServletResponse response) throws Exception;
}