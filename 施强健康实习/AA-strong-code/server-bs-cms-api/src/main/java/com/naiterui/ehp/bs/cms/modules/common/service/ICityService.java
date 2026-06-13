package com.naiterui.ehp.bs.cms.modules.common.service;

import com.naiterui.ehp.bs.cms.modules.city.vo.SkuProhibitAreaVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.B2cCityVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;

import java.util.List;

public interface ICityService {

    List<CityVO> queryCityList();

    /**
     * 根据id查询所有父类，type 值不为空进行筛选
     *
     * @author liuqiuyi
     * @date 2023/4/25 9:33
     */
    List<CityVO> queryParentList(Long id, Integer type);

    List<SkuProhibitAreaVO> findCityByType(Integer type);

    List<B2cCityVO> queryB2cCityList();
}
