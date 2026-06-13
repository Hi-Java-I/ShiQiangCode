package com.naiterui.ehp.bs.patient.dao.qrcode;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeStrategy;

/**
 * 医生自定义二维码策略持久化接口层
 *

 * @date 2018/11/21 14:21
 * @since 2.7.1
 */
public interface IDoctorCustomQrcodeStrategyDao extends IEntityDao<DoctorCustomQrcodeStrategy, Long> {
    /**
     * 根据id获取策略
     *
     * @param id
     *
     * @return
     */
    DoctorCustomQrcodeStrategy getValidById(Long id);
}
