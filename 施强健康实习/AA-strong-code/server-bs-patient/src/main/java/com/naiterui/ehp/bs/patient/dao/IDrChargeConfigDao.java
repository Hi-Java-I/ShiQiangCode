package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrChargeConfig;

/**
 * 医生诊费基础配置持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDrChargeConfigDao {

    /**
     * 查询所有服务
     * IDrChargeConfigDao.findDrChargeConfig()
     * @Author YongYang
     * @Date 2016年8月2日
     * @since 1.0.0
     * @return
     */
    List<DrChargeConfig> findAllDrChargeConfig();

}
