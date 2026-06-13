package com.drstrong.health.datasync.service.mall.product.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.datasync.dao.mybatis.mall.product.WesternMedicineMapper;
import com.drstrong.health.datasync.model.mall.product.WesternMedicineEntity;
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
public class WesternMedicineServiceImpl extends ServiceImpl<WesternMedicineMapper, WesternMedicineEntity> {
    @Resource
    private IncrementPrimaryKeyService incrementPrimaryKeyService;

    public Long saveOrUpdateEntity(WesternMedicineEntity westernMedicineEntity) {
        if (Objects.isNull(westernMedicineEntity) || Objects.isNull(westernMedicineEntity.getMedicineCode())) {
            log.error("保存或者更新西药库时参数为空，入参为：{}", JSONUtil.toJsonStr(westernMedicineEntity));
            throw new BusinessException("保存或者更新西药库时参数为空");
        }
        WesternMedicineEntity medicineEntity = lambdaQuery()
                .eq(WesternMedicineEntity::getMedicineCode, westernMedicineEntity.getMedicineCode())
                .eq(WesternMedicineEntity::getDelFlag, 0)
                .one();
        if (Objects.isNull(medicineEntity)) {
            westernMedicineEntity.setId(getIncrementValue());
            save(westernMedicineEntity);
        } else {
            westernMedicineEntity.setId(medicineEntity.getId());
            westernMedicineEntity.setVersion(null);
            updateById(westernMedicineEntity);
        }
        return westernMedicineEntity.getId();
    }

    public Long getIncrementValue() {
        return incrementPrimaryKeyService.getNextIdByTableName("pms_western_medicine");
    }
}
