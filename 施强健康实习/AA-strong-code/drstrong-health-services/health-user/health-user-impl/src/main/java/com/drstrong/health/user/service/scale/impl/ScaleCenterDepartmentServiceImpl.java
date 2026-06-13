package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterDepartmentMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterDepartmentEntity;
import com.drstrong.health.user.service.scale.IScaleCenterDepartmentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/16 14:49
 * @ClassName: ScaleCenterDepartmentServiceImpl
 * @Description : 量表中心关联科室ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterDepartmentServiceImpl extends ServiceImpl<ScaleCenterDepartmentMapper, ScaleCenterDepartmentEntity> implements IScaleCenterDepartmentService {

    @Override
    public List<ScaleCenterDepartmentEntity> queryScaleCenterDepartmentByAppTypeAndDepartmentId(Integer appType, Long departmentId) {
        if (ObjectUtil.isNull(departmentId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterDepartmentEntity> wrapper = Wrappers.<ScaleCenterDepartmentEntity>lambdaQuery()
                .eq(ObjectUtil.isNotNull(appType), ScaleCenterDepartmentEntity::getAppType, appType)
                .eq(ScaleCenterDepartmentEntity::getDepartmentId, departmentId)
                .eq(ScaleCenterDepartmentEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterDepartmentEntity> queryScaleCenterDepartmentByAppTypeAndDepartmentIdList(Integer appType, List<Long> departmentIdList) {
        if (CollectionUtil.isEmpty(departmentIdList)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterDepartmentEntity> wrapper = Wrappers.<ScaleCenterDepartmentEntity>lambdaQuery()
                .eq(ObjectUtil.isNotNull(appType), ScaleCenterDepartmentEntity::getAppType, appType)
                .in(ScaleCenterDepartmentEntity::getDepartmentId, departmentIdList)
                .eq(ScaleCenterDepartmentEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterDepartmentEntity> queryAllScaleCenterDepartmentByAppType(Integer appType) {
        LambdaQueryWrapper<ScaleCenterDepartmentEntity> wrapper = Wrappers.<ScaleCenterDepartmentEntity>lambdaQuery()
                .eq(ObjectUtil.isNotNull(appType), ScaleCenterDepartmentEntity::getAppType, appType)
                .eq(ScaleCenterDepartmentEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }

    @Override
    public List<ScaleCenterDepartmentEntity> queryDepartmentByAppTypeAndScaleCenterIds(Integer appType, List<Long> scaleCenterIdList) {
        if (CollectionUtil.isEmpty(scaleCenterIdList)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterDepartmentEntity> wrapper = Wrappers.<ScaleCenterDepartmentEntity>lambdaQuery()
                .eq(ObjectUtil.isNotNull(appType), ScaleCenterDepartmentEntity::getAppType, appType)
                .in(ScaleCenterDepartmentEntity::getScaleCenterId, scaleCenterIdList)
                .eq(ScaleCenterDepartmentEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
