package com.drstrong.health.eventcenter.feign.b2c;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.ActivityPatientExitGroupMqMsg;
import com.drstrong.health.common.mq.ConsultOrderMqMsg;
import com.drstrong.health.common.mq.JdLogisticsMqMsg;
import com.drstrong.health.common.mq.PrescriptionPostsaleStatusMqMsg;
import com.drstrong.health.order.mq.model.event.OrderHealthBdInfoEvent;
import com.drstrong.health.order.mq.model.event.OrderLimitBuyCacheEvent;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/7/28
 */
@FeignClient(name = ServiceNameConstants.B2C, url = "${feign.url.b2c}")
public interface B2cFeignClient {

    @PostMapping(value = "/inner/mq/b2c/jdLogisticsSubscribe")
    void jdLogisticsSubscribe(@RequestBody JdLogisticsMqMsg jdLogisticsMqMsg);

    @PostMapping(value = "/inner/mq/b2c/orderhalfHNoBuyNotice")
    void orderhalfHNoBuyNotice(@RequestBody ConsultOrderMqMsg consultMqMsg);


    @PostMapping(value = "/inner/mq/b2c/orderDeptInfo")
    void orderDeptInfo(@RequestBody OrderHealthBdInfoEvent orderHealthBdInfoEvent);

    @ApiOperation(value = "处方售后状态维护")
    @PostMapping("/inner/mq/b2c/changePrescriptionPostsaleStatus")
    void changePrescriptionPostsaleStatus(@RequestBody PrescriptionPostsaleStatusMqMsg prescriptionPostsaleStatusMqMsg);

    @ApiOperation(value = "记录限购缓存")
    @PostMapping("/inner/mq/b2c//recordLimitBuyCache")
    void recordLimitBuyCache(OrderLimitBuyCacheEvent msg);

    @ApiOperation(value = "临观西药处方发起售后患者退组")
    @PostMapping("/inner/mq/b2c/activityExitGroup")
    void activityExitGroup(ActivityPatientExitGroupMqMsg msg);

}
