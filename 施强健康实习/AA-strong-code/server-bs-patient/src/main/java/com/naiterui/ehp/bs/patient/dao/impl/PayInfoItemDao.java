package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PayInfoItem;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPayInfoItemDao;

/**
 * @Description 提供持久化服务接口

 * @version 2016年7月20日 上午16:34:25 by kumu
 * @since 1.0.0
 * @author xuchong
 */
@Repository
public class PayInfoItemDao extends DefaultBaseDaoImpl<PayInfoItem,Long> implements IPayInfoItemDao {

    @Override
    public List<PayInfoItem> getPayInfoItemByPatientAndReward(Long patientId, Long rewardId) {
        String hql = "From PayInfoItem payInfoItem where payInfoItem.patientId=? and payInfoItem.rewardId=?";
        return super.find(hql, new Object[] { patientId, rewardId });
    }

    @Override
    public void delPayInfoItemByConsultSession(Long consultSessionId) {
        String sql = "delete from pay_info_item where consult_session_id=?";
        super.executeSQL(sql, consultSessionId);
    }

}
