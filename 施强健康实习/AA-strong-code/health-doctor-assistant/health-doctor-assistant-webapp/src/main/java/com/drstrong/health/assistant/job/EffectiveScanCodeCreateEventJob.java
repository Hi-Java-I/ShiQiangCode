//package com.drstrong.health.assistant.job;
//
//import com.drstrong.health.assistant.service.IWorkOrderTaskService;
//import com.xxl.job.core.biz.model.ReturnT;
//import com.xxl.job.core.context.XxlJobHelper;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.time.LocalDate;
//
//@Slf4j
//public class EffectiveScanCodeCreateEventJob {
//
//    @Autowired
//    private IWorkOrderTaskService workOrderTaskService;
//
//    @XxlJob("startEffectiveScanCodeCreateEventJob")
//    public ReturnT<String> startEffectiveScanCodeCreateEventJob(String param) {
//        XxlJobHelper.log("xxl-job, startEffectiveScanCodeCreateEventJob start.");
//        startEffectiveScanCodeCreateEventHandler();
//        XxlJobHelper.log("xxl-job, startEffectiveScanCodeCreateEventJob end.");
//        return ReturnT.SUCCESS;
//    }
//
//    private void startEffectiveScanCodeCreateEventHandler() {
//        try {
//            LocalDate localDate = LocalDate.now().minusDays(1);
//            workOrderTaskService.effectiveScanCodeCreateEvent(localDate);
//        } catch (Exception e) {
//            XxlJobHelper.handleFail("有效扫码定时任务异常，请查看日志并处理");
//            log.error("startEffectivenessEvalCreateEventHandler fail", e);
//        }
//    }
//
//}
