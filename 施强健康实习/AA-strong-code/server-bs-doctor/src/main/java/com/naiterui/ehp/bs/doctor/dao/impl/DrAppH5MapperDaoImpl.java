package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrAppH5MapperDao;
import com.naiterui.ehp.bs.doctor.domain.DrAppH5Mapper;

/**
 * <pre>app与h5配置数据操作</pre>
 * @author gongbaoqiang
 * @date 2019/7/15 16:37
 * @since 1.0.0
 */
@Repository
public class DrAppH5MapperDaoImpl extends DefaultBaseDaoImpl<DrAppH5Mapper, Long> implements IDrAppH5MapperDao {

    @Override
    public DrAppH5Mapper findPreByAppVersionAndDeviceTyp(String appV, Integer type) {
        StringBuilder hql = new StringBuilder("from DrAppH5Mapper ");
        hql.append(" where appVersion<=? ")
           .append(" and deviceType=? ")
           .append(" order by appVersion DESC, h5Version DESC");
        List<DrAppH5Mapper> list = this.findByPage(hql.toString(), 1, 1, appV, type);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public DrAppH5Mapper findNewsOne() {
        StringBuilder hql = new StringBuilder("from DrAppH5Mapper ");
        hql.append(" order by h5Version DESC");
        List<DrAppH5Mapper> list = this.findByPage(hql.toString(), 1, 1);
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }
}
