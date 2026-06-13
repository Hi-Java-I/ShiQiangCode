package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterPushDrugMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterPushDrugEntity;
import com.drstrong.health.user.service.scale.IScaleCenterPushDrugService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author Zan
 * @Create 2025/10/15 14:25
 * @ClassName: ScaleCenterPushDrugServiceImpl
 * @Description : 量表中心关联推药ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterPushDrugServiceImpl extends ServiceImpl<ScaleCenterPushDrugMapper, ScaleCenterPushDrugEntity> implements IScaleCenterPushDrugService {

    @Override
    public ScaleCenterPushDrugEntity queryScaleCenterPushDrugByScaleCenterId(Long scaleCenterId) {
        if (ObjectUtil.isNull(scaleCenterId)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterPushDrugEntity> wrapper = Wrappers.<ScaleCenterPushDrugEntity>lambdaQuery()
                .eq(ScaleCenterPushDrugEntity::getScaleCenterId, scaleCenterId)
                .eq(ScaleCenterPushDrugEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }
}
