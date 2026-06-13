//package cn.strong.letao.work.order.job;
//
//import cn.strong.common.utils.JsonUtils;
//import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
//import cn.strong.letao.work.order.model.request.overdue.OverdueEventReq;
//import cn.strong.letao.work.order.service.WorkOrderService;
//import com.alibaba.fastjson.JSONObject;
//import com.xxl.job.core.biz.model.ReturnT;
//import com.xxl.job.core.handler.annotation.XxlJob;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.cloud.context.config.annotation.RefreshScope;
//import org.springframework.stereotype.Component;
//
//import javax.annotation.Resource;
//
///**
// * 施强健康--工单分配定时任务
// *
// */
//@Component
//@Slf4j
//@RefreshScope
//public class HealthDistributeJob {
//    @Resource
//    WorkOrderService workOrderService;
//
//    @XxlJob("healthDistributeJob")
//    public ReturnT<String> executeInternal(String param) {
//        if (log.isInfoEnabled()) {
//            log.info("overdueJob start");
//        }
//
//        WorkOrderEventReq workOrderEventReq=new WorkOrderEventReq();
//        workOrderEventReq.setEventName("healthDistributeEvent");
//        JSONObject jsonObject=JSONObject.parseObject(JsonUtils.toJSONString(workOrderEventReq));
//        workOrderService.eventHandler(jsonObject);
//        return ReturnT.SUCCESS;
//    }
//}
