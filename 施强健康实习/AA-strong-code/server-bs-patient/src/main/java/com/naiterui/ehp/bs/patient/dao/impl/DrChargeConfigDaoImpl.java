package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrChargeConfig;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrChargeConfigDao;

/**
 * 医生诊费基础配置持久化接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DrChargeConfigDaoImpl extends DefaultBaseDaoImpl<DrChargeConfig,Long> implements IDrChargeConfigDao {

    /**
     * 查询所有服务
     * IDrChargeConfigDao.findDrChargeConfig()
     * @Author YongYang
     * @Date 2016年8月2日
     * @since 1.0.0
     * @return
     */
    @Override
    public List<DrChargeConfig> findAllDrChargeConfig() {
        String hql = "FROM DrChargeConfig GROUP BY type";
        return find(hql);
    }

}
