package com.drstrong.health.order.job;

import com.drstrong.health.order.facade.IOrderInvoiceFacade;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * 退货后,订单开红票的订单任务
 *
 * @author liuqiuyi
 * @date 2022/8/25 19:29
 */
@Slf4j
public class OrderInvoiceRefundJob {
	@Resource
	IOrderInvoiceFacade orderInvoiceFacade;


	@XxlJob("orderInvoiceRefundJobHandler")
	protected ReturnT<String> invoiceRefundJobHandler(String param) {
		XxlJobHelper.log("xxl-job, orderInvoiceRefundJobHandler start.");
		log.info("orderInvoiceRefundJobHandler---start---->退货后,订单开红票的订单任务");

		try {
			orderInvoiceFacade.orderInvoiceRefund(param);
		} catch (Exception e) {
			log.error("invoke xxljob orderInvoiceRefundJobHandler fail !!", e);
			XxlJobHelper.log("xxl-job, orderInvoiceRefundJobHandler fail !!!,erorrMessage:{}", e.getMessage());
		}

		log.info("orderInvoiceRefundJobHandler---end---->退货后,订单开红票的订单任务");
		XxlJobHelper.log("xxl-job, orderInvoiceRefundJobHandler end.");
		return ReturnT.SUCCESS;
	}
}
