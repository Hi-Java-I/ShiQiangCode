package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.DrCustomChargeOrder;

/**
 * <P>功能描述 : 医生自定义收费服务订单DAO接口 </P>
 * <P>File name : IDrCustomChargeOrderDao </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 上午10:53</P>
 * @since 2.7
 */
public interface IDrCustomChargeOrderDao {

    /**
     * <P>功能描述 : 通过ID获取自定义服务收费 </P>
     * <P>Method Name : getCustomChargeId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:51:42</P>
     * @param id 主键ID
     * @return 自定义服务订单
     * @since 2.7
     */
    DrCustomChargeOrder get(long id);

    /**
     * <P>功能描述 : 根据自定义服务ID和自定义服务订单状态获取自定义服务订单 </P>
     * <P>Method Name : getCustomChargeId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:51:42</P>
     * @param customChargeId 自定服务ID
     * @param status 订单状态
     * @return 自定义服务订单 dr custom charge order
     * @since 2.7
     */
    DrCustomChargeOrder getCustomChargeId(long customChargeId, Integer[] status);

    /**
     * <P>功能描述 : 通过订单号查询订单信息 </P>
     * <P>Method Name : findByOrderSn </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 23:47:22</P>
     * @param orderSn 订单号
     * @return 订单信息 by order sn
     * @since 2.7
     */
    DrCustomChargeOrder getByOrderSn(String orderSn);

    /**
     * <P>功能描述 : 保存或者更新自定义服务订单 </P>
     * <P>Method Name : saveOrUpdate </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 22:47:35</P>
     * @param drCustomChargeOrder 需要保存或者更新的自定义服务订单
     * @since 2.7
     */
    void saveOrUpdate(DrCustomChargeOrder drCustomChargeOrder);

    /**
     * <P>功能描述 :通过主键ID将支付状态更新为支付中 </P>
     * <P>Method Name : updateNotifyPay </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-05 21:48:43</P>
     * @param id 主键ID
     * @return 执行记录条数
     * @since 2.7
     */
    int updateStatus(long id);

}
