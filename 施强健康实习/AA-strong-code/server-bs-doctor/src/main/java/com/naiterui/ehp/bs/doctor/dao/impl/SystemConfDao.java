package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.system.SystemConf;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ISystemConfDao;

/**
 * 系统配置Dao
 * @author mudou
 * @since 2.6.5
 */
@Repository
public class SystemConfDao extends DefaultBaseDaoImpl<SystemConf, Long> implements ISystemConfDao {

    /*
     * 按code获取配置
     */
    @Override
    public SystemConf getByCode(String confCode) {
        List<SystemConf> resultList = super.find(" FROM SystemConf WHERE confCode = ? ", confCode);
        if (null != resultList && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }
    /*
     * 更新
     */
    @Override
    public void update(SystemConf systemConf) {
        super.update(systemConf);
    }

    /*
     * 按对象删除
     */
    @Override
    public void remove(SystemConf systemConf) {
        super.remove(systemConf);
    }

    /*
     * 按主键删除
     */
    @Override
    public void removeById(Long confId) {
        super.removeById(confId);
    }

    /*
     * 按编码删除
     */
    @Override
    public void removeByCode(String confCode) {
        super.executeSQL(" delete FROM dr_system_conf WHERE conf_code = ? ", confCode);
    }
}
