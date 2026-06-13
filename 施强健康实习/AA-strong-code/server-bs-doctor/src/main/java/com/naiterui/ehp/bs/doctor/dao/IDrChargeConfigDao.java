package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrChargeConfig;

/**
 * 医生收费标准配置信息持久化接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDrChargeConfigDao {
    /**
     * 获取制定类型收费配置信息
     * IDrChargeConfigDao.getChargeConfigByType()
     * @Author Amber
     * @Date 2016年1月13日
     * @since 1.0.0
     * @param type
     * @param title
     * @return
     */
    DrChargeConfig getChargeConfigByTypeAndTitle(int type, int title);
}
