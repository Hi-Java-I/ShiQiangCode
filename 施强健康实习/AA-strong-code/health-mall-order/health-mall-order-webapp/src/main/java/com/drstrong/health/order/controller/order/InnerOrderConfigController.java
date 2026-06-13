package com.drstrong.health.order.controller.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.remote.api.order.OrderConfigRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author liuqiuyi
 * @date 2023/11/14 17:25
 */
@Slf4j
@RestController
@RequestMapping("/inner/order/config")
public class InnerOrderConfigController implements OrderConfigRemoteApi {
    @Resource
    OrderConfig orderConfig;

    /**
     * 校验是否启用供应链新业务
     * <p/>供应链四期上线后正式启用
     *
     * @return true-中药、西药、协定方、健康用品，都走order服务
     * @author liuqiuyi
     * @date 2023/11/14 17:17
     */
    @Override
    public Result<Boolean> checkUseNewBusiness() {
        return Result.success(orderConfig.checkUseNewBusiness());
    }
}
