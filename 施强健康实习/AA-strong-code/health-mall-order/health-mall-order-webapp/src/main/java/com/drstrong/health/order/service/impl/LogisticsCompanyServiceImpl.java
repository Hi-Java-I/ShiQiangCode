package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.order.constants.enums.DelFlagEnum;
import com.drstrong.health.order.dao.mybatis.LogisticsCompanyMapper;
import com.drstrong.health.order.dao.mysql.LogisticsCompanyDO;
import com.drstrong.health.order.service.ILogisticsCompanyService;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 物流公司服务类
 *
 * @since 2021-12-09
 */
@Service
public class LogisticsCompanyServiceImpl extends CustomServiceImpl<LogisticsCompanyMapper, LogisticsCompanyDO> implements ILogisticsCompanyService {

    @Override
    public LogisticsCompanyDO getLogisticsCompanyById(Long id) {
        return this.getById(id);
    }

    @Override
    public List<LogisticsCompanyDO> getLogisticsCompanyByIds(Set<Long> ids) {
        if (CollectionUtil.isEmpty(ids)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<LogisticsCompanyDO> queryWrapper = new LambdaQueryWrapper<LogisticsCompanyDO>()
                .in(LogisticsCompanyDO::getId, ids)
                .eq(LogisticsCompanyDO::getDelFlag, DelFlagEnum.UN_DELETED.getCode());
        return baseMapper.selectList(queryWrapper);
    }

    /**
     * 获取所有物流公司信息
     *
     * @return
     */
    @Override
    public Map<Long, String> getAllIdAndCodeMap() {
        List<LogisticsCompanyDO> list = this.list();
        return list.stream().collect(Collectors.toMap(LogisticsCompanyDO::getId, LogisticsCompanyDO::getCode));
    }
}
