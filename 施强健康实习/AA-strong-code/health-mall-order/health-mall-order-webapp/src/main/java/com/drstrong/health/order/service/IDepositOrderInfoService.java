package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.dao.mysql.DepositOrderInfoDO;

import java.util.List;

/**
 * <p>
 * 进销存订单信息 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
public interface IDepositOrderInfoService extends IService<DepositOrderInfoDO> {

    /**
     * @description: 根据订单编号查询进销存订单信息
     * @author: Mars
     * @date: 2021/12/25 23:20
     */
    DepositOrderInfoDO getDepositOrderInfoByOrderSn(String orderSn);

    /**
     * 根据orderId查询进销存订单信息（走索引）
     * @param orderId orderId
     * @return  进销存
     */
    DepositOrderInfoDO getDepositOrderInfoByOrderId(Long orderId);

    DepositOrderInfoDO getDepositOrderInfoByOrderIdAndConfirmStatus(Long orderId);

    List<DepositOrderInfoDO> getConfirmDepositOrderInfoList(Long storeId);

    /**
     * 根据订单编号列表批量查询订单
     * @param orderSns 订单编号列表
     * @return 查询所得列表
     */
    List<DepositOrderInfoDO> getByOrderSnList(List<String> orderSns);

    void updateDepositOrderReturned(String orderSn, Integer ReturnedStatus);


}
