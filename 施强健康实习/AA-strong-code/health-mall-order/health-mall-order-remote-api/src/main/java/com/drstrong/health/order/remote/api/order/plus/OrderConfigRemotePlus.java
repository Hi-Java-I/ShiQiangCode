package com.drstrong.health.order.remote.api.order.plus;

import com.drstrong.health.common.feign.BaseRemotePlus;
import com.drstrong.health.order.remote.api.order.OrderConfigRemoteApi;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;

/**
 * OrderConfigRemoteApi 的增强类
 *
 * @author liuqiuyi
 * @date 2023/11/14 17:19
 */
@Slf4j
public class OrderConfigRemotePlus extends BaseRemotePlus {
    @Resource
    OrderConfigRemoteApi orderConfigRemoteApi;

    /**
     * 校验是否启用供应链新业务
     * <p/>供应链四期上线后正式启用
     *
     * @return true-中药、西药、协定方、健康用品，都走order服务
     * @author liuqiuyi
     * @date 2023/11/14 17:17
     */
    public Boolean checkUseNewBusiness() {
        return execute(param -> orderConfigRemoteApi.checkUseNewBusiness(), Boolean.class);
    }
}
