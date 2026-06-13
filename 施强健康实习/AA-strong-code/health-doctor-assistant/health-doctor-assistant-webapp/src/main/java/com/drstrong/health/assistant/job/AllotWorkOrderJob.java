package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderService;
import com.drstrong.health.assistant.service.IWorkOrderTaskService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
public class AllotWorkOrderJob {

    @Autowired
    IWorkOrderService workOrderService;

    @Autowired
    private IWorkOrderTaskService workOrderTaskService;

    @XxlJob("startAllotWorkOrder")
    public ReturnT<String> startAllotWorkOrder(String param) {
        XxlJobHelper.log("xxl-job, startAllotWorkOrder start.");
        startAllotWorkOrderHandler();
        XxlJobHelper.log("xxl-job, startAllotWorkOrder end.");
        return ReturnT.SUCCESS;
    }

    private void startAllotWorkOrderHandler() {
        log.info("startAllotWorkOrder---start---->");
        try {
//            workOrderService.allotOrder();
            workOrderService.allotOrderSupportBD();
        } catch (Exception e) {
            log.error("startAllotWorkOrder fail", e);
        }
        log.info("startAllotWorkOrder---end---->");
    }

    @XxlJob("startAllotDaWorkOrder")
    public ReturnT<String> startAllotDaWorkOrder(String param) {
        XxlJobHelper.log("xxl-job, startAllotDaWorkOrder start.");
        allotDaWorkOrderHandler();
        XxlJobHelper.log("xxl-job, startAllotDaWorkOrder end.");
        return ReturnT.SUCCESS;
    }

    @XxlJob("startTimelyAllotDaWorkOrder")
    public ReturnT<String> startTimelyAllotDaWorkOrder(String workOrderId, List<String> erpSnList) {
        XxlJobHelper.log("xxl-job, startTimelyAllotDaWorkOrder start.");
        timelyAllotDaWorkOrderHandler(workOrderId, erpSnList);
        XxlJobHelper.log("xxl-job, startTimelyAllotDaWorkOrder end.");
        return ReturnT.SUCCESS;
    }

    private void timelyAllotDaWorkOrderHandler(String workOrderId, List<String> erpSnList) {
        log.info("timelyAllotDaWorkOrderHandler---start---->");
        try {
            workOrderTaskService.timelyAllotDaWorkOrder(workOrderId, erpSnList);
        } catch (Exception e) {
            log.error("timelyAllotDaWorkOrderHandler fail", e);
        }
        log.info("timelyAllotDaWorkOrderHandler---end---->");
    }

    private void allotDaWorkOrderHandler() {
        log.info("allotDaWorkOrderHandler---start---->");
        try {
            workOrderTaskService.allotDaWorkOrder();
        } catch (Exception e) {
            log.error("allotDaWorkOrderHandler fail", e);
        }
        log.info("allotDaWorkOrderHandler---end---->");
    }

    @XxlJob("startDaWarningTip")
    public ReturnT<String> startDaWarningTip(String param) {
        XxlJobHelper.log("xxl-job, daWarningTip start.");
        daWarningTip();
        XxlJobHelper.log("xxl-job, daWarningTip end.");
        return ReturnT.SUCCESS;
    }

    private void daWarningTip() {
        log.info("daWarningTipHandler---start---->");
        try {
            workOrderTaskService.daWarningTip();
        } catch (Exception e) {
            log.error("daWarningTipHandler fail", e);
        }
        log.info("daWarningTipHandler---end---->");
    }

    @XxlJob("startDaWarningNotAllotDeal")
    public ReturnT<String> startDaWarningNotAllotDeal(String param) {
        XxlJobHelper.log("xxl-job, daWarningNotAllotDeal start.");
        daWarningNotAllotDeal();
        XxlJobHelper.log("xxl-job, daWarningNotAllotDeal end.");
        return ReturnT.SUCCESS;
    }

    public void daWarningNotAllotDeal() {
        log.info("daWarningNotAllotDeal---start---->");
        try {
            workOrderTaskService.daWarningNotAllotDeal();
        } catch (Exception e) {
            log.error("daWarningNotAllotDeal fail", e);
        }
        log.info("daWarningNotAllotDeal---end---->");
    }
}
