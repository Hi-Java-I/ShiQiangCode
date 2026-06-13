package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.HealthMedicineMapper;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * <p>
 * 健康用品库 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Service
@Slf4j
public class HealthMedicineServiceImpl extends ServiceImpl<HealthMedicineMapper, HealthMedicineEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;


    public Long saveOrUpdateEntity(HealthMedicineEntity healthMedicineEntity) {
        if (Objects.isNull(healthMedicineEntity) || Objects.isNull(healthMedicineEntity.getMedicineCode())) {
            log.error("保存或者更新健康用品库时参数为空，入参为：{}", JSONUtil.toJsonStr(healthMedicineEntity));
            throw new BusinessException("保存或者更新健康用品库时参数为空");
        }
        HealthMedicineEntity medicineEntity = lambdaQuery()
                .eq(HealthMedicineEntity::getMedicineCode, healthMedicineEntity.getMedicineCode())
                .eq(HealthMedicineEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            healthMedicineEntity.setId(getIncrementValue());
            save(healthMedicineEntity);
        } else {
            healthMedicineEntity.setId(medicineEntity.getId());
            healthMedicineEntity.setVersion(null);
            updateById(healthMedicineEntity);
        }
        return healthMedicineEntity.getId();
    }


    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_health_medicine");
    }
}
