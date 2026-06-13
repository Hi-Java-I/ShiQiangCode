package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.PayInfoItem;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 订单打赏物品详情持久化接口
 * @Description 提供持久化服务接口
 * @see IEntityDao

 * @version 2016年7月20日 上午16:31:32 by kumu
 * @since 1.0.0
 */
public interface IPayInfoItemDao extends IEntityDao<PayInfoItem,Long> {

    List<PayInfoItem> getPayInfoItemByPatientAndReward(Long patientId, Long rewardId);

    void delPayInfoItemByConsultSession(Long consultSessionId);
}
