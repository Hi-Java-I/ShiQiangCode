package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.City;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 城市字典持久化接口
 * @see IEntityDao

 * @version 2015年6月24日 下午8:38:56 by Amber
 */
public interface ICityDao extends IEntityDao<City,Integer> {
    /**
     * 获取指定等级城市列表
     * @param type 等级，1：省；2市；3：区
     * @return List<City> <城市列表>
     * @History 2015年6月24日 下午9:01:04 by Amber
     */
    List<City> getCitiesByType(Integer type);

    /**
     * 根据城市名查询城市
     * @param name
     * @param type TODO
     * @return City <返回值描述>
     * @History 2015年7月2日 下午9:27:58 by Amber
     */
    City getCityByName(String name, Integer type);

    /**
     * 根据上级和名字查找城市
     * @param name 名字
     * @param parentCity 父级城市
     * @return City <返回值描述>
     * @History 2015年7月8日 下午2:44:18 by Amber
     */
    City getCity(String name, Integer parentCity);

}
