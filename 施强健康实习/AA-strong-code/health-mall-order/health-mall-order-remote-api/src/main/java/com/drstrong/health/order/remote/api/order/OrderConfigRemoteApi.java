package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @author liuqiuyi
 * @date 2023/11/14 17:15
 */
@FeignClient(value = ServiceNameConstants.ORDER, path = "/inner/order/config")
public interface OrderConfigRemoteApi {
    /**
     * 校验是否启用供应链新业务
     * <p/>供应链四期上线后正式启用
     *
     * @return true-中药、西药、协定方、健康用品，都走order服务
     * @author liuqiuyi
     * @date 2023/11/14 17:17
     */
    @GetMapping("/check/use-new-business")
    Result<Boolean> checkUseNewBusiness();
}
