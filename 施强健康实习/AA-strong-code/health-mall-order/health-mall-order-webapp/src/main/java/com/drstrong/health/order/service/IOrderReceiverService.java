package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.response.UpdateOrderAddressResp;
import com.drstrong.health.order.model.vo.OrderAddressVO;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * <p>
 * 订单扩展表：收货人信息存储 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface IOrderReceiverService extends IService<OrderReceiverDO> {

    /**
     * 根据订单编号查询订单接收者信息
     * @param orderSn 订单编号
     * @return
     */
    OrderReceiverDO findReceiverByOrderSn(String orderSn);

    /**
     * 根据订单编号查询订单接收者信息
     * @param orderSns 订单编号列表
     * @return
     */
    List<OrderReceiverDO> findReceiverByOrderSns(Set<String> orderSns);

    /**
     * 根据订单编号查询订单地址信息，并将查询的do对象转换为vo对象
     * @param parentOrderSn
     * @return
     */
    OrderAddressVO getOrderAddressVOByDO(String parentOrderSn);

    /**
     * 根据订单编号修改订单地址
     * @param orderAddressVO
     */
    Boolean updateByOrderSnAndSyncToMongo(OrderAddressVO orderAddressVO);

    /**
     * 根据订单编号查询购物订单接收者信息
     * @param parentOrderSn 订单编号
     * @param orderType 收货人订单类型
     * @return
     */
    OrderReceiverDO findReceiverByOrderSnAndOrderType(String parentOrderSn,Integer orderType);

    /**
     * 根据父订单编号修改收货地址
     * @param orderAddressVO
     * @param parentOrderSn
     * @return
     */
    boolean updateOrderAddressByParentOrderSn(OrderAddressVO orderAddressVO, String parentOrderSn);

    /**
     * 患者实际修改收货地址并同步Mongo
     * @param orderAddressVO
     * @return
     */
    UpdateOrderAddressResp updateByOrderSnAndSyncToMongoForPatient(String orderSn, OrderAddressVO orderAddressVO);

    /**
     * 根据手机号查询最近一次收货地址ID
     * @param ucPatientIdList
     * @return
     */
    Map<Long, Long> getLastShippingIdByUcPatientIdList(List<Long> ucPatientIdList);
}
