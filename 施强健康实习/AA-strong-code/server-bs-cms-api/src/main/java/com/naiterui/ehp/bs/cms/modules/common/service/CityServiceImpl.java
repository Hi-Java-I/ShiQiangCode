package com.naiterui.ehp.bs.cms.modules.common.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.modules.city.vo.SkuProhibitAreaVO;
import com.naiterui.ehp.bs.cms.modules.common.entity.City;
import com.naiterui.ehp.bs.cms.modules.common.mapper.CityMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.B2cCityVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.CityVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Slf4j
@AllArgsConstructor
public class CityServiceImpl implements ICityService {

    private final CityMapper cityMapper;


    @Override
    @Cacheable(value = CacheConstants.CITY)
    public List<CityVO> queryCityList() {
        List<CityVO> list = this.cityMapper.findAll();
        return BaseTree.listToTree(list);
    }

    /**
     * 根据id查询所有父类，type 值不为空进行筛选
     *
     * @param id
     * @param type
     * @author liuqiuyi
     * @date 2023/4/25 9:33
     */
    @Override
    public List<CityVO> queryParentList(Long id, Integer type) {
        LambdaQueryWrapper<City> queryWrapper = new LambdaQueryWrapper<City>().eq(City::getAvailable, 1);
        List<City> cityList = cityMapper.selectList(queryWrapper);
        if (CollectionUtil.isEmpty(cityList)) {
            log.info("未找到任何生效的省市区信息");
            return null;
        }
        // 获取父节点
        List<City> allParents = getAllParents(cityList, Lists.newArrayList(id));
        if (ObjectUtil.isNotNull(type)) {
            allParents.removeIf(city -> ObjectUtil.notEqual(city.getType(), type));
        }
        return BeanUtil.copyToList(allParents, CityVO.class);
    }

    private List<City> getAllParents(List<City> nodes, List<Long> idsToQuery) {
        Map<Long, City> nodeMap = Maps.newHashMapWithExpectedSize(nodes.size());
        // 将所有节点放到一个 Map 中，以便通过 ID 查找节点对象
        nodes.forEach(node -> nodeMap.put(node.getId(), node));

        Set<City> parents = new HashSet<>(8);
        for (Long id : idsToQuery) {
            City node = nodeMap.get(id);
            while (ObjectUtil.notEqual(node.getParentId(), 0L)) {
                // 如果该节点有父节点,获取父节点对象
                City parent = nodeMap.get(node.getParentId());
                // 将父节点加入到 Set 中
                parents.add(parent);
                // 将当前节点设置为父节点，继续查找父节点的父节点
                node = parent;
            }
        }
        return Lists.newArrayList(parents);
    }

    @Override
    public List<SkuProhibitAreaVO> findCityByType(Integer type) {
        return cityMapper.findCityByType(null, type);
    }

    @Override
    public List<B2cCityVO> queryB2cCityList() {
        List<B2cCityVO> list = this.cityMapper.findB2cCityAll();
        return BaseTree.listToTree(list);
    }
}
