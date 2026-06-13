package com.drstrong.health.assistant.job;

import com.drstrong.health.assistant.service.IWorkOrderService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.context.XxlJobHelper;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
public class FollowUpRemindCreateDaOrderJob {


    @Autowired
    IWorkOrderService workOrderService;

    @XxlJob("startFollowUpRemindCreateDaOrder")
    public ReturnT<String> startFollowUpRemindCreateDaOrder(String param) {
        XxlJobHelper.log("xxl-job, startFollowUpRemindCreateDaOrderHandler start.");
        startFollowUpRemindCreateDaOrderHandler(null);
        XxlJobHelper.log("xxl-job, startFollowUpRemindCreateDaOrderHandler end.");
        return ReturnT.SUCCESS;
    }

    private void startFollowUpRemindCreateDaOrderHandler(List<Long> ucDoctorIds) {
        log.info("startFollowUpRemindCreateDaOrderHandler---start---->");
        try {
            workOrderService.startFollowUpRemindCreateDaOrder(ucDoctorIds);
        } catch (Exception e) {
            log.error("startFollowUpRemindCreateDaOrderHandler fail", e);
        }
        log.info("startFollowUpRemindCreateDaOrderHandler---end---->");
    }

}
