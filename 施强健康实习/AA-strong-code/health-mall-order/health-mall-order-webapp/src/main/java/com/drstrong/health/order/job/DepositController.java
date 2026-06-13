package com.drstrong.health.order.job;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.SpringContextHolder;
import com.drstrong.health.order.facade.IOrderInvoiceFacade;
import com.drstrong.health.order.model.request.CompensationPolicyRequest;
import com.drstrong.health.order.model.request.DetectAndVerifyDataRequest;
import com.drstrong.health.order.service.IDepositBusinessService;
import com.drstrong.health.order.service.IOrderBusinessService;
import com.drstrong.health.order.service.IOrderInvoiceService;
import com.drstrong.health.order.service.IOrderService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 订单定时任务
 */
@Slf4j
@RestController
@RequestMapping("/inner/timedTask/order")
public class DepositController {

    @Resource
    private IDepositBusinessService depositBusinessService;

    @Resource
    private IOrderBusinessService orderBusinessService;

    @Resource
    private IOrderInvoiceFacade orderInvoiceFacade;

    @Resource
    private IOrderService orderService;

    /**
     * 系统自动轮询同步订单状态：十分钟
     * 兼容：中药 + 西药 + 健康辅助方
     */
    @RequestMapping("/syncOrderStatue")
    public ReturnT<String> syncOrderStatue() {
        log.info("syncOrderState---start---->系统自动同步三方订单状态");
        try {
            depositBusinessService.syncOrderStatue();
        } catch (Exception e) {
            log.error("syncOrderState fail", e);
        }
        log.info("xxl-job, syncOrderState end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 系统处方到进销存：每天凌晨1点
     * 兼容：中药 + 西药 + 健康辅助方
     * 兜底操作
     */
    @RequestMapping("/sendOrderDeposit")
    public ReturnT<String> sendOrderDeposit() {
        XxlJobHelper.log("xxl-job, sendOrderDeposit start.");
        log.info("sendOrderDepositJob---start---->系统发送中药处方到进销存");
        try {
            depositBusinessService.sendOrderDeposit(null, null);
        } catch (Exception e) {
            log.error("sendOrderDepositJob fail", e);
        }
        log.info("sendOrderDepositJob---end---->");
        XxlJobHelper.log("xxl-job, sendOrderDeposit end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 更新物流轨迹:十分钟执行一次
     * 兼容：中药 + 西药 + 健康辅助方
     */
    @RequestMapping("/logistice")
    public ReturnT<String> logistice() {
        XxlJobHelper.log("xxl-job, logistice start.");
        log.info("logisticeJob---start---->系统定时任务更新物流轨迹");
        try {
            orderBusinessService.refreshLogisticsAndReceivedOrder();
        } catch (Exception e) {
            log.error("logisticeJob fail", e);
        }
        log.info("logisticeJob---end---->");
        XxlJobHelper.log("xxl-job, logistice end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 系统自动轮询天江处方查询确认中药订单状态
     */
    @RequestMapping("/systemAutoConfirmChinese")
    public ReturnT<String> systemAutoConfirmChinese() {
        XxlJobHelper.log("xxl-job, systemAutoConfirmChinese start.");
        log.info("systemAutoConfirmChineseJob---start---->系统自动轮询天江处方查询确认中药订单状态");
        try {
            orderBusinessService.systemAutoConfirmChinese();
        } catch (Exception e) {
            log.error("systemAutoConfirmChineseJob fail", e);
        }
        log.info("systemAutoConfirmChineseJob---end---->");
        XxlJobHelper.log("xxl-job, systemAutoConfirmChinese end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 退货后,订单开红票的订单任务
     */
    @RequestMapping("/orderInvoiceRefund")
    public ReturnT<String> orderInvoiceRefundJob() {
        XxlJobHelper.log("xxl-job, orderInvoiceRefundHttpJob start.");
        log.info("orderInvoiceRefundHttpJob---start---->退货后,订单开红票的订单任务");
        try {
            orderInvoiceFacade.orderInvoiceRefund(null);
        } catch (Exception e) {
            log.error("invoke invoiceRefundJobHandler fail !!", e);
        }
        log.info("orderInvoiceRefundHttpJob---end---->退货后,订单开红票的订单任务");
        XxlJobHelper.log("xxl-job, orderInvoiceRefundHttpJob end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 系统自动确认收货：每天凌晨1点
     * 发货时间超过15天未完成的订单 --> 已完成
     * 兼容：中药 + 西药 + 健康辅助方
     */
    @RequestMapping("/receivedOverdueOrder")
    public ReturnT<String> receivedOverdueOrderJob() {
        XxlJobHelper.log("xxl-job, receivedOverdueOrderHttpJob start.");
        log.info("receivedOverdueOrderHttpJob---start---->");
        try {
            IOrderBusinessService orderBusinessService = SpringContextHolder.getBean(IOrderBusinessService.class);
            orderBusinessService.receivedOverdueOrder();
        } catch (Exception e) {
            log.error("receivedOverdueOrderHttpJob fail", e);
        }
        log.info("receivedOverdueOrderHttpJob---end---->");
        XxlJobHelper.log("xxl-job, receivedOverdueOrderHttpJob end.");
        return ReturnT.SUCCESS;
    }

    /**
     * 手动后门接口：完成某一个订单
     */
    @RequestMapping("/receivedOneOrder")
    public ReturnT<String> receivedOneOrder(String orderSn) {
        log.info("receivedOneOrder---start---->");
        try {
            IOrderBusinessService orderBusinessService = SpringContextHolder.getBean(IOrderBusinessService.class);
            orderBusinessService.receivedOneOrder(orderSn);
        } catch (Exception e) {
            log.error("receivedOneOrder fail", e);
        }
        log.info("receivedOneOrder---end---->");
        return ReturnT.SUCCESS;
    }

    /**
     * 定时查询和同步指定范围的发票结果：三十分钟一次
     */
    @RequestMapping("/updateInvoiceStatusByQueryResult")
    public ReturnT<String> updateInvoiceStatusByQueryResultJob() {
        XxlJobHelper.log("xxl-job, updateInvoiceStatusByQueryResultHttpJob start.");
        log.info("updateInvoiceStatusByQueryResultHttpJob---start---->");
        try {
            IOrderInvoiceService orderInvoiceService = SpringContextHolder.getBean(IOrderInvoiceService.class);
            orderInvoiceService.updateInvoiceStatusByQueryResult();
        } catch (Exception e) {
            log.error("updateInvoiceStatusByQueryResultHttpJob fail", e);
        }
        log.info("updateInvoiceStatusByQueryResultHttpJob---end---->");
        XxlJobHelper.log("xxl-job, updateInvoiceStatusByQueryResultHttpJob end.");
        return ReturnT.SUCCESS;
    }

    @RequestMapping("/scanCache/mycurInvoiceCallback")
    protected ReturnT<String> invoiceCallbackJob(String param) {
        XxlJobHelper.log("xxl-job, invoiceCallbackJob start.");
        log.info("invoiceCallbackJobHandler---start---->定时任务扫描缓存失败回调");
        try {
            orderInvoiceFacade.maycurInvoiceCallback(param);
        } catch (Exception e) {
            log.error("invoke xxljob invoiceCallbackJob fail !!", e);
            XxlJobHelper.log("xxl-job, invoiceCallbackJob fail !!!,erorrMessage:{}", e.getMessage());
        }
        log.info("invoiceCallbackJob---end---->定时任务扫描缓存失败回调");
        XxlJobHelper.log("xxl-job, invoiceCallbackJob end.");
        return ReturnT.SUCCESS;
    }

    @RequestMapping("/orderInvoiceFailAlarm")
    protected ReturnT<String> orderInvoiceFailAlarmJob(String param) {
        XxlJobHelper.log("xxl-job, orderInvoiceFailAlarmJob start.");
        log.info("orderInvoiceFailAlarmJob---start---->开票失败预警提醒");
        try {
            orderInvoiceFacade.orderInvoiceFailAlarm(param);
        } catch (Exception e) {
            log.error("invoke xxljob orderInvoiceFailAlarmJob fail !!", e);
            XxlJobHelper.log("xxl-job, orderInvoiceFailAlarmJob fail !!!,erorrMessage:{}", e.getMessage());
        }
        log.info("orderInvoiceFailAlarmJob---end---->开票失败预警提醒");
        XxlJobHelper.log("xxl-job, orderInvoiceFailAlarmJob end.");
        return ReturnT.SUCCESS;
    }


    @PostMapping("/detectAndVerifyData")
    public Result<Void> detectAndVerifyData(@RequestBody DetectAndVerifyDataRequest request) {
        log.info("开始进行数据检测");
        orderService.detectAndVerifyData(request);
        return Result.success();
    }

    /**
     * 订单状态校验,用于及时发现订单流转过程中,因为业务异常导致订单状态卡主,不能及时流转的问题
     *
     * @author liuqiuyi
     * @date 2025/5/25 21:27
     */
    @PostMapping("/orderStatusCheck")
    public Result<Void> orderStatusCheck() {
        orderBusinessService.orderStatusExceptionCheck();
        return Result.success();
    }
}
