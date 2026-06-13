package com.naiterui.ehp.bs.doctor.dao;

import java.io.Serializable;

import com.naiterui.ehp.bp.domain.system.SystemConf;

/**
 * 医生系统配置Dao
 * @author mudou
 * @since 2.6.5
 */
public interface ISystemConfDao {

    /**
     * 按code获取配置
     * SystemConfDao.getByCode()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param confCode
     * @return
     */
    SystemConf getByCode(String confCode);

    /**
     * 保存
     * SystemConfDao.save()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param systemConf
     * @return
     */
    Serializable save(SystemConf systemConf);

    /**
     * 更新
     * SystemConfDao.update()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param systemConf
     */
    void update(SystemConf systemConf);

    /**
     * 按对象删除
     * SystemConfDao.remove()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param systemConf
     */
    void remove(SystemConf systemConf);

    /**
     * 按主键删除
     * SystemConfDao.removeById()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param confId
     */
    void removeById(Long confId);

    /**
     * 按编码删除
     * SystemConfDao.removeByCode()
     * @Author mudou
     * @Date 2016年11月14日
     * @since 2.6.5
     * @param confCode
     */
    void removeByCode(String confCode);
}