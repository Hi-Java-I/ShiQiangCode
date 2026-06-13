package com.naiterui.ehp.bs.cms.modules.common.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.city.vo.SkuProhibitAreaVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.City;
import com.naiterui.ehp.bs.cms.modules.maintain.po.CmsCityPO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.B2cCityVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@DS(DsName.EHP)
public interface CityMapper extends BaseMapper<City> {

    @Transactional(readOnly = true)
    List<CityVO> findAll();

    /**
     * 适合cmsCity的数据
     * @return
     */
    @Transactional(readOnly = true)
    List<CmsCityPO> findCmsAll();
    
    /**
     * 根据Type 获取城市信息
     * @return
     */
    @Transactional(readOnly = true)
    List<CmsCityPO> findCmsByType(@Param("type") Integer type);
    
    /**
     * 从cmsCity中查找城市信息
     * @return
     */
    @Transactional(readOnly = true)
    List<CmsCityPO> findCmsCityByIds(@Param("cityIdSet") Set<Long> cityIdSet);

    @Transactional(readOnly = true)
    Set<Long> findCmsCityIdsByParentIds(@Param("cityIdSet") Set<Long> cityIdSet);

    /**
     * 根据Type 获取城市信息
     * @return
     */
    @Transactional(readOnly = true)
    List<SkuProhibitAreaVO> findCityByType(@Param("parentId") Long parentId, @Param("type") Integer type);

    //List<SkuProhibitAreaVO> findCityByType(@Param("type") Integer type);

    @Transactional(readOnly = true)
    List<B2cCityVO> findB2cCityAll();

    City selectCmsCityById(@Param("cityId") Long cityId);
}
