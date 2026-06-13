package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.HealthMedicineSpecificationsMapper;
import com.drstrong.health.datasync.model.mall.product.HealthMedicineSpecificationsEntity;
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
public class HealthMedicineSpecificationsServiceImpl extends ServiceImpl<HealthMedicineSpecificationsMapper, HealthMedicineSpecificationsEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public void saveOrUpdateEntity(HealthMedicineSpecificationsEntity healthMedicineSpecificationsEntity) {
        if (Objects.isNull(healthMedicineSpecificationsEntity) || Objects.isNull(healthMedicineSpecificationsEntity.getSpecCode())) {
            log.error("保存或者更新健康用品规格库时参数为空，入参为：{}", JSONUtil.toJsonStr(healthMedicineSpecificationsEntity));
            throw new BusinessException("保存或者更新健康用品规格库时参数为空");
        }
        HealthMedicineSpecificationsEntity medicineEntity = lambdaQuery()
                .eq(HealthMedicineSpecificationsEntity::getSpecCode, healthMedicineSpecificationsEntity.getSpecCode())
                .eq(HealthMedicineSpecificationsEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            healthMedicineSpecificationsEntity.setId(getIncrementValue());
            save(healthMedicineSpecificationsEntity);
        } else {
            healthMedicineSpecificationsEntity.setId(medicineEntity.getId());
            healthMedicineSpecificationsEntity.setVersion(null);
            updateById(healthMedicineSpecificationsEntity);
        }
    }


    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_health_medicine_specifications");
    }
}
