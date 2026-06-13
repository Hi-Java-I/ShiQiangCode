package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.dao.mybatis.mall.product.MedicineClassificationMapper;
import com.drstrong.health.datasync.model.mall.product.MedicineClassificationEntity;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/6/7 11:27
 */
@Slf4j
@Service
public class MedicineClassificationServiceImpl extends ServiceImpl<MedicineClassificationMapper, MedicineClassificationEntity> {

    private final List<MedicineClassificationEntity> ALL_Entity = Lists.newArrayListWithCapacity(500);

    public List<MedicineClassificationEntity> queryAll() {
        if (CollectionUtil.isNotEmpty(ALL_Entity)) {
            return ALL_Entity;
        }
        LambdaQueryWrapper<MedicineClassificationEntity> queryWrapper = new LambdaQueryWrapper<MedicineClassificationEntity>()
                .eq(MedicineClassificationEntity::getDelFlag, DelFlagEnum.NO.getValue());
        List<MedicineClassificationEntity> medicineClassificationEntityList = baseMapper.selectList(queryWrapper);
        ALL_Entity.addAll(medicineClassificationEntityList);
        return ALL_Entity;
    }

    public Long getTopParentId(Long id) {
        return findTopParentId(queryAll(), id);
    }


    /**
     * 递归方法，用于找到给定id的最顶层parentId
     */
    private Long findTopParentId(List<MedicineClassificationEntity> allEntities, Long id) {
        MedicineClassificationEntity entity = getMedicineClassificationById(allEntities, id);
        if (entity == null) {
            return null;
        }
        Long parentId = entity.getParentId();
        if (ObjectUtil.equal(parentId, 0L)) {
            // 已经找到最顶层的parentId
            return entity.getId();
        } else {
            // 递归查找上一层的parentId
            return findTopParentId(allEntities, parentId);
        }
    }

    private MedicineClassificationEntity getMedicineClassificationById(List<MedicineClassificationEntity> allEntities, Long id) {
        return allEntities.stream()
                .filter(entity -> entity.getId().equals(id))
                .findFirst()
                .orElse(null);
    }
}
