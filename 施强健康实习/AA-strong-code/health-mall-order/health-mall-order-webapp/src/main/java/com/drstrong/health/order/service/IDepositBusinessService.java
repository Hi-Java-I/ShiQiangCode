package com.drstrong.health.order.service;


import com.drstrong.health.ware.mq.model.SupplierStatusChangeEvent;

import java.util.List;

/**
 * @description: 进销存业务类
 * @author: Mars
 * @date: 2021/12/26 11:54
 */
public interface IDepositBusinessService {

    /**
     * 定时任务系统发送处方订单到进销存
     */
    void sendOrderDeposit(List<Integer> orderStatusList, Long assignSupplierId);

    /**
     * 系统自动轮训中宝处方查询确认中药订单状态
     */
    void systemAutoConfirmChinese();

    /**
     * 系统自动轮询同步订单状态
     */
    void syncOrderStatue();

    /**
     * 供应商状态变更后,自动触发订单重新推送供应商
     *
     * @author liuqiuyi
     * @date 2024/3/6 15:27
     */
    void doSupplierStatusChange(SupplierStatusChangeEvent supplierStatusChangeEvent);
}
