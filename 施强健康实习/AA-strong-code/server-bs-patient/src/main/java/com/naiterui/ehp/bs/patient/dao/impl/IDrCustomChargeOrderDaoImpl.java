package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.Date;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.constants.PayStatus;
import com.naiterui.ehp.bp.domain.DrCustomChargeOrder;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrCustomChargeOrderDao;

/**
 * <P>功能描述 : 医生自定义收费服务订单dao实现 </P>
 * <P>File name : DrCustomChargeOrderImpl </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 上午10:53</P>
 */
@Repository
public class IDrCustomChargeOrderDaoImpl extends DefaultBaseDaoImpl<DrCustomChargeOrder,Long> implements IDrCustomChargeOrderDao {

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
    @Override
    public DrCustomChargeOrder get(long id) {
        return super.get(id);
    }

    /**
     * <P>功能描述 : 根据自定义服务ID和自定义服务订单状态获取自定义服务订单 </P>
     * <P>Method Name : getCustomChargeId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:51:42</P>
     * @since 2.7
     * @param customChargeId 自定服务ID
     * @param status 订单状态
     * @return 自定义服务订单
     */
    @Override
    public DrCustomChargeOrder getCustomChargeId(long customChargeId, Integer[] status) {

        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("drCustomChargeId", customChargeId));

        if (status.length > 0) {
            // 订单支付状态
            detachedCriteria.add(Restrictions.in("payStatus", status));
        }

        return super.findByCriteriaUnique(detachedCriteria);

    }

    /**
     * <P>功能描述 : 通过订单号查询订单信息 </P>
     * <P>Method Name : findByOrderSn </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 23:47:22</P>
     * @param orderSn 订单号
     * @return 订单信息
     * @since 2.7
     */
    @Override
    public DrCustomChargeOrder getByOrderSn(String orderSn) {
        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("orderSn", orderSn));

        return super.findByCriteriaUnique(detachedCriteria);
    }

    /**
     * <P>功能描述 : 保存或者更新自定义服务订单 </P>
     * <P>Method Name : saveOrUpdate </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 22:47:35</P>
     * @param drCustomChargeOrder 需要保存或者更新的自定义服务订单
     * @since 2.7
     */
    @Override
    public void saveOrUpdate(DrCustomChargeOrder drCustomChargeOrder) {

        Long drCustomChargeOrderId = drCustomChargeOrder.getId();

        // 如果ID为空，那么就认为是保存，如果有ID，那么认为是更新，其实这里应该判断bean的状态
        if (drCustomChargeOrderId == null) {

            drCustomChargeOrder.setPayStatus(PayStatus.WAIT_PAY.getValue());// 新创建的订单肯定是待支付的
            drCustomChargeOrder.setCreatedAt(new Date());// 创建时间
            drCustomChargeOrder.setCreatedBy("system");// 创建人
            drCustomChargeOrder.setVersion(0);

        } else {

            drCustomChargeOrder.setChangedAt(new Date());// 修改时间
            drCustomChargeOrder.setChangedBy("system");// 修改人

        }

        super.saveOrUpdate(drCustomChargeOrder);

    }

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
    @Override
    public int updateStatus(long id) {
        String sql = "UPDATE dr_custom_charge_order dcco SET dcco.pay_status = 4  WHERE dcco.id = ? and dcco.pay_status = 1";
        return super.executeSQLResult(sql, id);
    }

}
