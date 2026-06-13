package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.City;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.ICityDao;

/**
 * 城市持久化实现
 * @see DefaultBaseDaoImpl、ICityDao

 * @version 2015年6月24日 下午8:59:45 by Amber
 */
@Repository
public class CityDao extends DefaultBaseDaoImpl<City,Integer> implements ICityDao {

    @Override
    public List<City> getCitiesByType(Integer type) {
        String hql = "from City where type = ? and available = ?";
        List<City> results = super.find(hql, new Object[] { type, CommonConstant.AVAILABLE_VALID });
        return results;
    }

    @Override
    public City getCityByName(String name, Integer type) {
        String hql = "from City where name like ? and type = ?";
        List<City> result = super.find(hql, "%" + name + "%", type);
        return result.size() > 0 ? result.get(0) : null;
    }

    @Override
    public City getCity(String name, Integer parentCity) {
        String hql = "from City where name like ? and parent_id = ?";
        List<City> result = super.find(hql, "%" + name + "%", parentCity);
        return result.size() > 0 ? result.get(0) : null;
    }

}
