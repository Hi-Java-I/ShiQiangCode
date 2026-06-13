package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.Date;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrCustomCharge;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrCustomChargeDao;

/**
 * <P>功能描述 : 医生自定义服务收费DAO实现 </P>
 * <P>File name : DrCustomChargeDaoImpl </P>
 * <P>Author : 王泽浩 </P>
 * <P>E-Mail : 1028625100@qq.com </P>
 * <P>Date : 2017/3/30 上午10:51</P>
 */
@Repository
public class DrCustomChargeDaoImpl extends DefaultBaseDaoImpl<DrCustomCharge,Long> implements IDrCustomChargeDao {

    /**
     * <P>功能描述 : 通过ID获取结果 </P>
     * <P>Method Name : get </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-01 17:23:21</P>
     * @param id 主键ID
     * @return 个性化服务
     * @since 2.7
     */
    @Override
    public DrCustomCharge get(long id) {
        return super.get(id);
    }

    /**
     * <P>功能描述 :保存或者更新 </P>
     * <P>Method Name : saveOrUpdate </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-04-08 12:01:51</P>
     * @param customCharge 需要更新的自定义收费
     * @since 2.7
     */
    @Override
    public void saveOrUpdate(DrCustomCharge customCharge) {
        customCharge.setChangedAt(new Date());
        customCharge.setChangedBy("system");
        super.saveOrUpdate(customCharge);
    }

    /**
     * <P>功能描述 : 通过ID获取自定义服</P>
     * <P>Method Name : getCustomChargeByPatientId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:07:12</P>
     * @param patientId 患者ID
     * @param customChargeId 自定义服务ID
     * @return 自定义服务
     * @since 2.7
     */
    @Override
    public DrCustomCharge getCustomChargeByPatientId(long patientId, long customChargeId) {

        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("id", customChargeId));

        // 患者ID
        detachedCriteria.add(Restrictions.eq("patientId", patientId));

        return super.findByCriteriaUnique(detachedCriteria);

    }

    /**
     * <P>功能描述 : 通过ID获取自定义服</P>
     * <P>Method Name : getCustomChargeByPatientId </P>
     * <P>Author : 王泽浩 </P>
     * <P>E-Mail : 1028625100@qq.com </P>
     * <P>Date : 2017-03-30 21:07:12</P>
     * @param patientId 患者ID
     * @param customChargeId 自定义服务ID
     * @param status 支付状态
     * @return 自定义服务
     * @since 2.7
     */
    @Override
    public DrCustomCharge getCustomChargeByPatientId(long patientId, long customChargeId, int status) {

        // 构建标准的查询条件
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 自定服务ID
        detachedCriteria.add(Restrictions.eq("id", customChargeId));

        // 患者ID
        detachedCriteria.add(Restrictions.eq("patientId", patientId));

        // 必须是未购买的服务
        detachedCriteria.add(Restrictions.eq("status", status));

        return super.findByCriteriaUnique(detachedCriteria);
    }

}
