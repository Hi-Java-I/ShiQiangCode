package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterDrugSettingMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterDrugSettingEntity;
import com.drstrong.health.user.service.scale.IScaleCenterDrugSettingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/15 14:16
 * @ClassName: ScaleCenterDrugSettingServiceImpl
 * @Description : 量表中心关联推荐药品配置ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterDrugSettingServiceImpl extends ServiceImpl<ScaleCenterDrugSettingMapper, ScaleCenterDrugSettingEntity> implements IScaleCenterDrugSettingService {

    @Override
    public List<ScaleCenterDrugSettingEntity> queryScaleCenterDrugSettingByScaleCenterId(Long scaleCenterId) {
        if (ObjectUtil.isNull(scaleCenterId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<ScaleCenterDrugSettingEntity> wrapper = Wrappers.<ScaleCenterDrugSettingEntity>lambdaQuery()
                .eq(ScaleCenterDrugSettingEntity::getScaleCenterId, scaleCenterId)
                .eq(ScaleCenterDrugSettingEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.list(wrapper);
    }
}
