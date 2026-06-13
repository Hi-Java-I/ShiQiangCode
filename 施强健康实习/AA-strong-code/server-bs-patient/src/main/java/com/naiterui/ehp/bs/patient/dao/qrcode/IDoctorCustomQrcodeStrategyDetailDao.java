package com.naiterui.ehp.bs.patient.dao.qrcode;

import java.util.List;
import java.util.Set;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeStrategyDetail;

/**
 * 医生自定义二维码策略明细持久化接口层
 *

 * @date 2018/11/20 15:14
 * @since 2.7.1
 */
public interface IDoctorCustomQrcodeStrategyDetailDao extends IEntityDao<DoctorCustomQrcodeStrategyDetail, Long> {
    /**
     * 根据策略id获取策略明细
     *
     * @param strategyId
     *
     * @return
     */
    List<DoctorCustomQrcodeStrategyDetail> getByStrategyId(Long strategyId);

    /**
     * 根据多个策略ID批量获取发送策略详情
     *
     * @param strategyIdSet
     *
     * @return
     */
    List<DoctorCustomQrcodeStrategyDetail> getByStrategyIdSet(Set strategyIdSet);
}
