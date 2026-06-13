package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.dao.UcLaborRelationsDao;
import com.drstrong.health.user.entity.UcLaborRelationsEntity;
import com.drstrong.health.user.service.ucenter.IUcLaborRelationsService;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class UcLaborRelationsServiceImpl extends ServiceImpl<UcLaborRelationsDao, UcLaborRelationsEntity> implements IUcLaborRelationsService {

    @Override
    public UcLaborRelationsEntity getByUcUserId(Long ucUserId) {

        QueryWrapper<UcLaborRelationsEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda().eq(UcLaborRelationsEntity::getUcUserId, ucUserId)
                            .orderByDesc(UcLaborRelationsEntity::getId)
                            .last("LIMIT 1");
        return this.getOne(queryWrapper);
    }

    @Override
    public Map<Long, Integer> getLaborStatusByUcUserIds(List<Long> ucUserIds) {
        if (CollUtil.isEmpty(ucUserIds)) {
            return Maps.newHashMap();
        }

        QueryWrapper<UcLaborRelationsEntity> queryWrapper = Wrappers.query();
        queryWrapper.lambda().in(UcLaborRelationsEntity::getUcUserId, ucUserIds)
                .eq(UcLaborRelationsEntity::getDelFlag, YesNoEnum.NO.getValue());


        List<UcLaborRelationsEntity> result = list(queryWrapper);
        return result.stream().collect(Collectors.toMap(UcLaborRelationsEntity::getUcUserId, UcLaborRelationsEntity::getLaborStatus, (v1, v2) -> v1));
    }
}
