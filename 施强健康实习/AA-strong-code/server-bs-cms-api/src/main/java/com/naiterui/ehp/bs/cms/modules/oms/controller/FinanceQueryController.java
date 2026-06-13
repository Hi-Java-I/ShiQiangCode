package com.naiterui.ehp.bs.cms.modules.oms.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.request.*;
import com.drstrong.health.order.model.vo.*;
import com.drstrong.health.order.remote.api.order.CmsFinanceQueryRemoteApi;
import com.drstrong.health.product.model.response.result.BusinessException;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.*;
import io.swagger.annotations.Api;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.util.List;
import java.util.Objects;

/**
 * @author huangpeng
 * @description FinanceQueryController
 * @since 2024/1/24
 */
@Api(tags = "Cms端财务管理查询远程接口")
@RestController
@RequestMapping("/finance")
public class FinanceQueryController {

    @Resource
    private CmsFinanceQueryRemoteApi cmsFinanceQueryRemoteApi;

    /**
     * 治疗方案明细分页
     *
     * @param treatmentPlanDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/treatmentPlanDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:treatmentPlanDetail')")
    public ResultVO<Page<TreatmentPlanPurchaseDetailVO>> pageQueryTreatmentPlanDetail(@RequestBody TreatmentPlanDetailRequest treatmentPlanDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryTreatmentPlanDetail(treatmentPlanDetailRequest);
    }

    /**
     * 治疗方案明细列表导出
     *
     * @param treatmentPlanDetailRequest
     * @return
     */
    @PostMapping({"/export/treatmentPlanDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:treatmentPlanDetail:list')")
    public void queryTreatmentPlanDetailList(@RequestBody TreatmentPlanDetailRequest treatmentPlanDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ResultVO<List<TreatmentPlanPurchaseDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryTreatmentPlanDetailList(treatmentPlanDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("财务管理-治疗方案明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<TreatmentPlanDetailExcelVO> treatmentPlanDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), TreatmentPlanDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), TreatmentPlanDetailExcelVO.class).sheet("财务管理-治疗方案明细").doWrite(treatmentPlanDetailExcelVOS);
    }

    /**
     * 协定方订单明细分页
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderAgreementDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:agreementDetail')")
    public ResultVO<Page<OrderAgreementDetailVO>> pageQueryOrderAgreementDetailVO(@RequestBody OrderAgreementDetailRequest orderAgreementDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderAgreementDetailVO(orderAgreementDetailRequest);
    }

    /**
     * 协定方订单明细列表导出
     *
     * @param orderAgreementDetailRequest
     * @return
     */
    @PostMapping({"/export/orderAgreementDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:agreementDetail:list')")
    public void queryOrderAgreementDetailList(@RequestBody OrderAgreementDetailRequest orderAgreementDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ResultVO<List<OrderAgreementDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderAgreementDetailList(orderAgreementDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("财务管理-协定方明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderAgreementDetailExcelVO> orderAgreementDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderAgreementDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderAgreementDetailExcelVO.class).sheet("财务管理-协定方明细").doWrite(orderAgreementDetailExcelVOS);
    }

    /**
     * 协定方发票分页
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderAgreementInvoice"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:agreementInvoice')")
    public ResultVO<Page<OrderAgreementInvoiceVO>> pageQueryOrderAgreementInvoiceVO(@RequestBody OrderAgreementInvoiceRequest orderAgreementInvoiceRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderAgreementInvoiceVO(orderAgreementInvoiceRequest);
    }

    /**
     * 协定方发票列表导出
     *
     * @param orderAgreementInvoiceRequest
     * @return
     */
    @PostMapping({"/export/orderAgreementInvoiceList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:agreementInvoice:list')")
    public void queryOrderAgreementInvoiceList(@RequestBody OrderAgreementInvoiceRequest orderAgreementInvoiceRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        ResultVO<List<OrderAgreementInvoiceVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderAgreementInvoiceList(orderAgreementInvoiceRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        //可以防止中文乱码
        String fileName = URLEncoder.encode("财务管理-协定方发票", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderAgreementInvoiceExcelVO> orderAgreementInvoiceExcelVOList = BeanUtil.copyToList(listResultVO.getData(), OrderAgreementInvoiceExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderAgreementInvoiceExcelVO.class).sheet("财务管理-协定方发票").doWrite(orderAgreementInvoiceExcelVOList);
    }

    /**
     * 分页查询订单商品购买明细
     *
     * @param orderDrugPurchaseDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderDrugDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:drugDetail')")
    public com.drstrong.health.ware.model.result.ResultVO<Page<OrderDrugPurchaseDetailVO>> pageQueryOrderDrugDetail(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderDrugDetail(orderDrugPurchaseDetailRequest);
    }

    /**
     * 订单商品购买明细导出
     *
     * @throws Exception
     */
    @PostMapping({"/export/orderDrugDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:drugDetail:list')")
    public void exportOrderDrugDetailList(@RequestBody OrderDrugPurchaseDetailRequest orderDrugPurchaseDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        com.drstrong.health.ware.model.result.ResultVO<List<OrderDrugPurchaseDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderDrugDetailList(orderDrugPurchaseDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            if (Objects.nonNull(listResultVO.getMsg())) {
                throw new BusinessException(listResultVO.getMsg());
            }
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("财务管理-商品购买明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderDrugPurchaseDetailExcelVO> orderDrugPurchaseDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderDrugPurchaseDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderDrugPurchaseDetailExcelVO.class).sheet("财务管理-商品购买明细").doWrite(orderDrugPurchaseDetailExcelVOS);
    }

    /**
     * 分页查询订单商品售后明细
     *
     * @param orderDrugPostsaleDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderDrugPostsaleDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:drugPostsaleDetail')")
    public com.drstrong.health.ware.model.result.ResultVO<Page<OrderDrugPostsaleDetailVO>> pageQueryOrderDrugPostsaleDetail(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderDrugPostsaleDetail(orderDrugPostsaleDetailRequest);
    }

    /**
     * 订单商品售后明细导出
     *
     * @throws Exception
     */
    @PostMapping({"/export/orderDrugPostsaleDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:drugPostsaleDetail:list')")
    public void exportOrderDrugPostsaleDetailList(@RequestBody OrderDrugPostsaleDetailRequest orderDrugPostsaleDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        com.drstrong.health.ware.model.result.ResultVO<List<OrderDrugPostsaleDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderDrugPostsaleDetailList(orderDrugPostsaleDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            if (Objects.nonNull(listResultVO.getMsg())) {
                throw new BusinessException(listResultVO.getMsg());
            }
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("财务管理-商品退款明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderDrugPostsaleDetailExcelVO> orderDrugPostsaleDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderDrugPostsaleDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderDrugPostsaleDetailExcelVO.class).sheet("财务管理-商品退款明细").doWrite(orderDrugPostsaleDetailExcelVOS);
    }

    /**
     * 分页查询订单运费明细
     *
     * @param orderFreightIncomeDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderFreightIncomeDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:freightIncomeDetail')")
    public com.drstrong.health.ware.model.result.ResultVO<Page<OrderFreightIncomeDetailVO>> pageQueryOrderFreightIncomeDetail(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderFreightIncomeDetail(orderFreightIncomeDetailRequest);
    }

    /**
     * 订单运费明细导出
     *
     * @throws Exception
     */
    @PostMapping({"/export/orderFreightIncomeList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:orderFreightIncome:list')")
    public void exportOrderFreightIncomeDetailList(@RequestBody OrderFreightIncomeDetailRequest orderFreightIncomeDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        com.drstrong.health.ware.model.result.ResultVO<List<OrderFreightIncomeDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderFreightIncomeDetailList(orderFreightIncomeDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            if (Objects.nonNull(listResultVO.getMsg())) {
                throw new BusinessException(listResultVO.getMsg());
            }
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("财务管理-运费收入明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderFreightIncomeDetailExcelVO> orderFreightIncomeDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderFreightIncomeDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderFreightIncomeDetailExcelVO.class).sheet("财务管理-运费收入明细").doWrite(orderFreightIncomeDetailExcelVOS);
    }

    /**
     * 分页查询订单运费售后明细
     *
     * @param orderFreightPostsaleDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderFreightPostsaleDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:freightPostsaleDetail')")
    public com.drstrong.health.ware.model.result.ResultVO<Page<OrderFreightPostsaleDetailVO>> pageQueryOrderFreightPostsaleDetail(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderFreightPostsaleDetail(orderFreightPostsaleDetailRequest);
    }

    /**
     * 订单运费明细售后导出
     *
     * @throws Exception
     */
    @PostMapping({"/export/orderFreightPostsaleDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:freightPostsaleDetail:list')")
    public void exportOrderFreightPostsaleDetailList(@RequestBody OrderFreightPostsaleDetailRequest orderFreightPostsaleDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        com.drstrong.health.ware.model.result.ResultVO<List<OrderFreightPostsaleDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderFreightPostsaleDetail(orderFreightPostsaleDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            if (Objects.nonNull(listResultVO.getMsg())) {
                throw new BusinessException(listResultVO.getMsg());
            }
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("财务管理-运费退款明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderFreightPostsaleDetailExcelVO> orderFreightPostsaleDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderFreightPostsaleDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderFreightPostsaleDetailExcelVO.class).sheet("财务管理-运费退款明细").doWrite(orderFreightPostsaleDetailExcelVOS);
    }

    /**
     * 分页查询订单发票
     *
     * @param orderInvoiceDetailRequest
     * @return
     */
    @PostMapping({"/pageQuery/orderInvoiceDetail"})
    @PreAuthorize("hasPermission(authenticated,'page:query:order:orderInvoiceDetail')")
    public com.drstrong.health.ware.model.result.ResultVO<Page<OrderInvoiceDetailVO>> pageQueryOrderInvoiceDetailVO(@RequestBody OrderInvoiceDetailRequest orderInvoiceDetailRequest) {
        return cmsFinanceQueryRemoteApi.pageQueryOrderInvoiceDetailVO(orderInvoiceDetailRequest);
    }

    /**
     * 订单发票明细导出
     *
     * @throws Exception
     */
    @PostMapping({"/export/orderInvoiceDetailList"})
    @PreAuthorize("hasPermission(authenticated,'export:order:orderInvoiceDetail:list')")
    public void exportOrderInvoiceDetailList(@RequestBody OrderInvoiceDetailRequest orderInvoiceDetailRequest, HttpServletRequest request, HttpServletResponse response) throws Exception {
        com.drstrong.health.ware.model.result.ResultVO<List<OrderInvoiceDetailVO>> listResultVO = cmsFinanceQueryRemoteApi.queryOrderInvoiceDetailVOList(orderInvoiceDetailRequest);
        if (Objects.isNull(listResultVO) || CollectionUtil.isEmpty(listResultVO.getData())) {
            if (Objects.nonNull(listResultVO.getMsg())) {
                throw new BusinessException(listResultVO.getMsg());
            }
            throw new BusinessException("下载失败，不支持空白表格导出");
        }
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("财务管理-发票明细", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        List<OrderInvoiceDetailExcelVO> orderInvoiceDetailExcelVOS = BeanUtil.copyToList(listResultVO.getData(), OrderInvoiceDetailExcelVO.class);
        EasyExcel.write(response.getOutputStream(), OrderInvoiceDetailExcelVO.class).sheet("财务管理-发票明细").doWrite(orderInvoiceDetailExcelVOS);
    }
}

