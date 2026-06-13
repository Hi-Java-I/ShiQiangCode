package com.drstrong.health.eventcenter.feign.evaluation;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 *
 * @author xushaohua
 * @date 2022/8/30
 */
@FeignClient(name = ServiceNameConstants.HEALTH_EVALUATION, url = "${feign.url.evaluation}")
public interface EvaluationClient {

    @PostMapping(value = "/inner/mq/evaluation/pennant/payback")
    void pennantRewardPayback(@RequestBody PayNotifyBusinessMsg msg);


}
