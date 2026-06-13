package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrCustomCharge;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrCustomChargeDao;

/**
 * <P>功能描述 : 医生自定义服务收费DAO实现 </P>
 * <P>File name : DrCustomChargeDaoImpl </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 上午10:51</P>
 */
@Repository
public class DrCustomChargeDaoImpl extends DefaultBaseDaoImpl<DrCustomCharge, Long> implements IDrCustomChargeDao {

    @Override
    public void saveOrUpdate(DrCustomCharge customCharge) {
        Long drCustomChargeOrderId = customCharge.getId();

        // 如果ID为空，那么就认为是保存，如果有ID，那么认为是更新，其实这里应该判断bean的状态
        if (drCustomChargeOrderId == null) {

            customCharge.setStatus(DrCustomCharge.BUY_STATUS_NOT);// 新创建的订单肯定是待支付的
            customCharge.setCreatedAt(new Date());// 创建时间
            customCharge.setCreatedBy("system");// 创建人
            customCharge.setVersion(0);

        } else {

            customCharge.setChangedAt(new Date());// 修改时间
            customCharge.setChangedBy("system");// 修改人

        }

        super.saveOrUpdate(customCharge);

    }

    /**
     * <P>功能描述 : 通过ID获取自定义服</P>
     * <P>Method Name : getCustomChargeByPatientId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:07:12</P>
     * @param doctorId 医生ID
     * @param customChargeId 自定义服务ID
     * @param status 支付状态
     * @return 自定义服务
     * @since 2.7
     */
    @Override
    public DrCustomCharge getCustomChargeByDctorId(long doctorId, long customChargeId) {
        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("id", customChargeId));

        // 患者ID
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));

        return super.findByCriteriaUnique(detachedCriteria);
    }

    /**
     * 通过主键id获取自定义服务
     * IDrCustomChargeDao.getCustomChargeById()
     * @Author fanjiandong
     * @Date 2017年4月3日
     * @since 1.0.0
     * @param customChargeId 自定义服务ID
     * @return
     */
    @Override
    public DrCustomCharge getCustomChargeById(long customChargeId) {

        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("id", customChargeId));

        return super.findByCriteriaUnique(detachedCriteria);

    }

}
