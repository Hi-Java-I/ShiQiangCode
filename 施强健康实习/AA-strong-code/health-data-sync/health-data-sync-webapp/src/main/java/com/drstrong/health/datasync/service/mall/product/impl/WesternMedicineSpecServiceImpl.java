package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineSpecificationsMapper;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineSpecificationsEntity;
import com.drstrong.health.datasync.service.mall.common.IncrementPrimaryKeyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * <p>
 * 西药库 服务实现类
 * </p>
 *
 * @author zzw
 * @since 2023-06-07
 */
@Service
@Slf4j
public class WesternMedicineSpecServiceImpl extends ServiceImpl<WesternMedicineSpecificationsMapper, WesternMedicineSpecificationsEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public Long saveOrUpdateEntity(WesternMedicineSpecificationsEntity westernMedicineSpecificationsEntity) {
        if (Objects.isNull(westernMedicineSpecificationsEntity) || Objects.isNull(westernMedicineSpecificationsEntity.getSpecCode())) {
            log.error("保存或者更新药品规格时参数为空，入参为：{}", JSONUtil.toJsonStr(westernMedicineSpecificationsEntity));
            throw new BusinessException("保存或者更新药品规格时参数为空");
        }
        WesternMedicineSpecificationsEntity medicineEntity = lambdaQuery()
                .eq(WesternMedicineSpecificationsEntity::getSpecCode, westernMedicineSpecificationsEntity.getSpecCode())
                .eq(WesternMedicineSpecificationsEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            westernMedicineSpecificationsEntity.setId(getIncrementValue());
            save(westernMedicineSpecificationsEntity);
        } else {
            westernMedicineSpecificationsEntity.setId(medicineEntity.getId());
            westernMedicineSpecificationsEntity.setVersion(null);
            updateById(westernMedicineSpecificationsEntity);
        }
        return westernMedicineSpecificationsEntity.getId();
    }

    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_western_medicine_specifications");
    }
}
