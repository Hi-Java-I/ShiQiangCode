package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PayInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPayInfoDao;

@Repository
public class PayInfoDaoImpl extends DefaultBaseDaoImpl<PayInfo,Long> implements IPayInfoDao {

    @Override
    public PayInfo findByUserAndOrderSn(long userId, int userType, String orderSn) {
        String hql = "from PayInfo where orderSn = ? and userId = ? and userType = ?";
        List<PayInfo> list = super.find(hql, new Object[] { orderSn, userId, userType });
        if (!list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public PayInfo findByUserAndExtId(long userId, int userType, String extId) {
        String hql = "from PayInfo where userId = ? and userType = ? and extId = ?";
        List<PayInfo> list = super.find(hql, new Object[] { userId, userType, extId });
        if (!list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public PayInfo findByOrderSn(String orderSn) {
        String hql = "from PayInfo where orderSn = ? ";
        List<PayInfo> list = super.find(hql, new Object[] { orderSn });
        if (!list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public PayInfo findByRewardId(long rewardId) {
        String hql = "from PayInfo where oid=? order by id desc";
        List<PayInfo> payInfoList = super.find(hql, new Object[] { rewardId });
        return payInfoList.size() > 0 ? payInfoList.get(0) : null;
    }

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
    @Override
    public int updateStatus(String orderSn) {
        String sql = "update pay_info pi set pi.`status` = 3 where pi.order_sn = ? and pi.`status`=0";
        return super.executeSQLResult(sql, orderSn);
    }

    @Override
    public void updateOrderStatusByOrderNo(String orderNo, Integer status) {
        String sql = "update pay_info set status=? where order_sn=?";
        super.executeSQL(sql, status, orderNo);
    }

}
