package com.drstrong.health.user.service.scale.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.user.dao.ScaleCenterResultAiMapper;
import com.drstrong.health.user.entity.scale.ScaleCenterResultAiEntity;
import com.drstrong.health.user.service.scale.IScaleCenterResultAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @Author Zan
 * @Create 2025/11/24 12:04
 * @ClassName: ScaleCenterResultAiServiceImpl
 * @Description : 量表中心测评结果AI ServiceImpl
 */
@Service
@Slf4j
public class ScaleCenterResultAiServiceImpl extends ServiceImpl<ScaleCenterResultAiMapper, ScaleCenterResultAiEntity> implements IScaleCenterResultAiService {

    /**
     * 根据量表测评结果ID查询AI测评结果
     */
    @Override
    public ScaleCenterResultAiEntity queryAiResultByScaleResultId(Long scaleResultId) {
        if (ObjectUtil.isNull(scaleResultId)) {
            return null;
        }
        LambdaQueryWrapper<ScaleCenterResultAiEntity> wrapper = Wrappers.<ScaleCenterResultAiEntity>lambdaQuery()
                .eq(ScaleCenterResultAiEntity::getScaleResultId, scaleResultId)
                .eq(ScaleCenterResultAiEntity::getDelFlag, DelFlagEnum.NO.getValue());
        return this.getOne(wrapper);
    }
}
