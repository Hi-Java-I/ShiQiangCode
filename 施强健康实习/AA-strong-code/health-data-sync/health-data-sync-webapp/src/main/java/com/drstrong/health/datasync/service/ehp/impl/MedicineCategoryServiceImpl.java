package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.MedicineCategoryMapper;
import com.drstrong.health.datasync.model.ehp.entity.MedicineCategory;
import com.drstrong.health.datasync.service.ehp.MedicineCategoryService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/2/1 14:58
 */
@Slf4j
@Service
public class MedicineCategoryServiceImpl extends ServiceImpl<MedicineCategoryMapper, MedicineCategory> implements MedicineCategoryService {
    @Override
    public List<MedicineCategory> queryByProductIdAndStatus(Long productId) {
        if (Objects.isNull(productId)) {
            return Lists.newArrayList();
        }
        return lambdaQuery().eq(MedicineCategory::getProductId, productId).eq(MedicineCategory::getInvalid, 0).list();
    }
}
