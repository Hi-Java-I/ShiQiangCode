package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.PayInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IPayInfoDao extends IEntityDao<PayInfo,Long> {

    PayInfo findByUserAndOrderSn(long userId, int userType, String orderSn);

    PayInfo findByUserAndExtId(long userId, int userType, String extId);

    PayInfo findByOrderSn(String orderSn);

    PayInfo findByRewardId(long rewardId);

    /**
     * <P>功能描述 : 使用SQL更新订单状态 </P>
     * <P>Method Name : updateNotifyPay </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-05 21:29:15</P>
     * @param orderSn 订单号
     * @return 执行记录条数
     * @since 2.7
     */
    int updateStatus(String orderSn);

    void updateOrderStatusByOrderNo(String orderNo, Integer status);
}
