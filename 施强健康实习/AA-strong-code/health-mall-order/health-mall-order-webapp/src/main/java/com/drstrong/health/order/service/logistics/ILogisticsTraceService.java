package com.drstrong.health.order.service.logistics;

import com.drstrong.health.order.model.bo.LogisticsInfoBO;

/**
 * 查询物流接口，所有的物流公司需要实现该接口
 */
public interface ILogisticsTraceService {

    LogisticsInfoBO getTrace(String deliveryId, String phone);

    /**
     * 查询物流轨迹，有一些需要通过供应商进行区分，所以需要传入供应商类型
     *
     * @author liuqiuyi
     * @date 2024/3/28 20:10
     */
    LogisticsInfoBO getTrace(String deliveryId, String phone, String supplierCode);
}
