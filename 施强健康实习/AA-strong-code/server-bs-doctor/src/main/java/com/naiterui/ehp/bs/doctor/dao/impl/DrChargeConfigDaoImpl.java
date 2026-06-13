package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrChargeConfig;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrChargeConfigDao;

/**
 * 医生收费标准配置信息持久化接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrChargeConfigDaoImpl extends DefaultBaseDaoImpl<DrChargeConfig, Long> implements
        IDrChargeConfigDao {

    @Override
    public DrChargeConfig getChargeConfigByTypeAndTitle(int type, int title) {
        String hql = "FROM DrChargeConfig where type = ?";
        List<DrChargeConfig> chargeConfigs = this.find(hql, type);
        return chargeConfigs.size() == 0 ? null : chargeConfigs.get(0);
    }

}
