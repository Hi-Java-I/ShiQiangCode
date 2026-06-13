package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.model.entity.OrderInvoiceDO;
import com.drstrong.health.order.model.request.invoice.InvoiceBuildRequest;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.request.invoice.MaycurInvoiceCallBackRequest;
import com.drstrong.health.order.model.response.invoice.InvoiceBuildResponse;
import com.drstrong.health.order.model.response.invoice.MaycurCallbackResponse;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.InvoiceButtonVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 订单电子发票相关服务
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
@Service
public interface IOrderInvoiceService extends IService<OrderInvoiceDO> {

    String getInvoiceQueryUrl(String orderSn);

    /**
     * @description: 定时查询和同步指定范围的发票结果
     * @author: Mars
     * @date: 2022/1/5 10:18
     */
    void updateInvoiceStatusByQueryResult();

    /**
     * @description: 根据订单号列表查看订单发票状态
     * @author: Mars
     * @date: 2022/1/10 11:33
     */
    Map<String, Integer> getOrderInvoiceStatus(List<String> orderSnList);


    /**
     * 申请红票 参考 com.naiterui.ehp.bs.b2c.order.service.IOrderInvoiceNewJobService#refundInvoice
     * @param orderSn
     * @return
     */
    void applyRedInvoice(String orderSn);

    /**
     * 开红票前校验 参考 com.naiterui.ehp.bs.b2c.order.service.IOrderInvoiceNewJobService#checkBeforeRefundInvoice
     * @param orderSn
     * @return
     */
    OrderInvoiceDO checkBeforeRefundInvoice(String orderSn);

    /**
     * 发票按钮显示 参考 代码来源张志煋 com.naiterui.ehp.bs.b2c.order.service.IOrderInvoiceNewJobService#button
     * @param orderSn
     * @return
     */
    InvoiceButtonVO button(String orderSn);

    /**
     * 蓝票红票回调 参考 com.naiterui.ehp.bs.b2c.order.service.IOrderInvoiceNewJobService#invoiceSaleCallback
     * @description: 回调处理：开票中 -> 开票成功 / 开票失败
     * @param: content
     */
    void allInvoiceSaleCallback(String content) throws BusinessException;

    /**
     * 蓝票红票回调，提供 b2c 调用主要逻辑，回调地址只能配置一个
     * @param request
     * @return
     * @throws BusinessException
     */
    NuonuoResponse invoiceCallback(InvoiceCallbackRequest request) throws BusinessException;

	/**
	 * 根据订单编号和订单开票类型,查询开票信息
	 *
	 * @author liuqiuyi
	 * @date 2022/12/1 16:16
	 */
	OrderInvoiceDO findOrderInvoiceByOrderSnAndType(String orderSn, Integer invoiceType);

    /**
     * 获取中药开票信息
     * @param orderSn
     * @return
     */
    InvoiceBuildResponse meiKeBuildInvoiceInfo(String orderSn);

    /**
     * 中药申请开票接口
     * @param invoiceBuildRequest
     */
    void meiKeBuildInvoice(InvoiceBuildRequest invoiceBuildRequest);


    /**
     * maycur蓝票红票回调
     * @param request
     * @return
     * @throws BusinessException
     */
    MaycurCallbackResponse maycurInvoiceCallback(MaycurInvoiceCallBackRequest request) throws BusinessException;


    /**
     * 重新开票
     * @param orderSn
     * @return
     */
    void reApplyMaycurInvoice(String orderSn);


    /**
     * 申请开红票
     * @param orderSn
     */
    void applyMaycurRedInvoice(String orderSn);


    /**
     * 最近一次开票
     * @param orderSn
     * @param invoiceType
     * @return
     */
    OrderInvoiceDO findLastInvoiceByOrderSnAndType(String orderSn, Integer invoiceType);
}
