package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.DictMapper;
import com.drstrong.health.datasync.dao.mybatis.mall.product.MedicineUsageMapper;
import com.drstrong.health.datasync.model.ehp.entity.MedicineDefaultUsageEntity;
import com.drstrong.health.datasync.model.mall.product.MedicineUsageEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import com.drstrong.health.product.model.entity.dict.DictEntity;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 药品规格用法用量 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Service
@Slf4j
public class MedicineUsageServiceImpl extends ServiceImpl<MedicineUsageMapper, MedicineUsageEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    @Resource
    DictMapper dictMapper;

    public void saveOrUpdateEntity(MedicineUsageEntity medicineUsageEntity) {
        if (Objects.isNull(medicineUsageEntity) || Objects.isNull(medicineUsageEntity.getRelationId())) {
            log.error("保存或者更新药品用法用量时参数为空，入参为：{}", JSONUtil.toJsonStr(medicineUsageEntity));
            throw new BusinessException("保存或者更新药品用法用量时参数为空");
        }
        MedicineUsageEntity medicineEntity = lambdaQuery()
                .eq(MedicineUsageEntity::getRelationId, medicineUsageEntity.getRelationId())
                .eq(MedicineUsageEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            medicineUsageEntity.setId(getIncrementValue());
            save(medicineUsageEntity);
        } else {
            medicineUsageEntity.setId(medicineEntity.getId());
            medicineUsageEntity.setVersion(null);
            updateById(medicineUsageEntity);
        }
    }


    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_medicine_usage");
    }

    /**
     * 根据类型获取字典
     *
     * @author liuqiuyi
     * @date 2024/1/30 11:39
     */
    public List<DictEntity> queryByDictType(String dictType) {
        if (StrUtil.isBlank(dictType)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<DictEntity> queryWrapper = new LambdaQueryWrapper<DictEntity>()
                .eq(DictEntity::getDictType, dictType)
                .eq(DictEntity::getDelFlag, 0);
        return dictMapper.selectList(queryWrapper);
    }

    /**
     * 根据老的用法用量,转成新架构的的用法用量
     *
     * @author liuqiuyi
     * @date 2024/1/30 11:39
     */
    public String buildNewFrequency(MedicineDefaultUsageEntity medicineDefaultUsageEntity) {
        if (ObjectUtil.isNull(medicineDefaultUsageEntity)) {
            return "";
        }
        // TODO 这里的对应关系需要产品最终确定
        return "";
    }
}
