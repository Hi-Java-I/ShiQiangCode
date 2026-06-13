package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.mall.product.LabelInfoMapper;
import com.drstrong.health.product.enums.SystemFlagEnum;
import com.drstrong.health.product.model.entity.label.LabelInfoEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/6/7 11:27
 */
@Slf4j
@Service
public class LabelInfoServiceImpl extends ServiceImpl<LabelInfoMapper, LabelInfoEntity> {

    public LabelInfoEntity queryByStoreIdAndName(String name, Long storeId, Long backCategoryId) {
        if (StrUtil.isBlank(name) || Objects.isNull(storeId)) {
            return null;
        }
        return lambdaQuery().eq(LabelInfoEntity::getLabelName, name)
                .eq(LabelInfoEntity::getStoreId, storeId)
                .eq(LabelInfoEntity::getSystemFlag, SystemFlagEnum.SYSTEM.getCode())
                .eq(LabelInfoEntity::getBackstageCategoryId, backCategoryId)
                .eq(LabelInfoEntity::getDelFlag, 0).one();
    }

    public LabelInfoEntity querySystemByStoreIdAndName(String name, Long storeId, Long backCategoryId) {
        if (StrUtil.isBlank(name) || Objects.isNull(storeId)) {
            return null;
        }
        return lambdaQuery().eq(LabelInfoEntity::getLabelName, name)
                .eq(LabelInfoEntity::getStoreId, storeId)
                .eq(LabelInfoEntity::getSystemFlag, SystemFlagEnum.SYSTEM.getCode())
                .eq(LabelInfoEntity::getBackstageCategoryId, backCategoryId)
                .eq(LabelInfoEntity::getSystemFlag, 1)
                .eq(LabelInfoEntity::getDelFlag, 0).one();
    }
}
