package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DeviceToken;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDeviceTokenDao;

@Repository
public class DeviceTokenDaoImpl extends DefaultBaseDaoImpl<DeviceToken, Long> implements IDeviceTokenDao {

    @Override
    public DeviceToken findDeviceTokenByToken(String token) {
        String hql = "from DeviceToken where deviceToken = ? ";
        List<DeviceToken> list = super.find(hql, token);
        if(list==null||list.size()<=0){
            return null;
        }
        return list.get(0);
    }

}
