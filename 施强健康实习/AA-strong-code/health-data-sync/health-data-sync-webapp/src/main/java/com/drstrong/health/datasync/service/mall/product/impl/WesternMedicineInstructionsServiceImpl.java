package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineInstructionsMapper;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineInstructionsEntity;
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
public class WesternMedicineInstructionsServiceImpl extends ServiceImpl<WesternMedicineInstructionsMapper, WesternMedicineInstructionsEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public void saveOrUpdateEntity(WesternMedicineInstructionsEntity westernMedicineInstructionsEntity) {
        if (Objects.isNull(westernMedicineInstructionsEntity) || Objects.isNull(westernMedicineInstructionsEntity.getMedicineId())) {
            log.error("保存或者更新药品说明时参数为空，入参为：{}", JSONUtil.toJsonStr(westernMedicineInstructionsEntity));
            throw new BusinessException("保存或者更新药品说明时参数为空");
        }
        WesternMedicineInstructionsEntity medicineEntity = lambdaQuery()
                .eq(WesternMedicineInstructionsEntity::getMedicineId, westernMedicineInstructionsEntity.getMedicineId())
                .eq(WesternMedicineInstructionsEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            westernMedicineInstructionsEntity.setId(getIncrementValue());
            save(westernMedicineInstructionsEntity);
        } else {
            westernMedicineInstructionsEntity.setId(medicineEntity.getId());
            westernMedicineInstructionsEntity.setVersion(null);
            updateById(westernMedicineInstructionsEntity);
        }
    }

    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_western_medicine_instructions");
    }
}
