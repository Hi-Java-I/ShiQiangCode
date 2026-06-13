package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.mall.product.MedicineDynamicsAttributeMapper;
import com.drstrong.health.product.model.entity.medication.MedicineDynamicsAttributeEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2024/4/24 16:29
 */
@Slf4j
@Service
public class MedicineDynamicsAttributeServiceImpl extends ServiceImpl<MedicineDynamicsAttributeMapper, MedicineDynamicsAttributeEntity> {

    public void saveOrUpdateDynamicsAttribute(List<MedicineDynamicsAttributeEntity> medicineDynamicsAttributeEntityList) {
        medicineDynamicsAttributeEntityList.forEach(medicineDynamicsAttributeEntity -> {
            MedicineDynamicsAttributeEntity dbEntity = lambdaQuery().eq(MedicineDynamicsAttributeEntity::getMedicineCode, medicineDynamicsAttributeEntity.getMedicineCode())
                    .eq(MedicineDynamicsAttributeEntity::getAttributeId, medicineDynamicsAttributeEntity.getAttributeId())
                    .eq(MedicineDynamicsAttributeEntity::getCategoryId, medicineDynamicsAttributeEntity.getCategoryId())
                    .eq(MedicineDynamicsAttributeEntity::getDelFlag, 0)
                    .one();
            if (ObjectUtil.isNull(dbEntity)) {
                save(medicineDynamicsAttributeEntity);
            } else {
                dbEntity.setAttributeValue(medicineDynamicsAttributeEntity.getAttributeValue());
                updateById(dbEntity);
            }
        });
    }
}
