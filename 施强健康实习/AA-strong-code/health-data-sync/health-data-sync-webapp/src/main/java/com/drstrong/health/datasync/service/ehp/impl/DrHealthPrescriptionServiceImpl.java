package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.DrHealthPrescriptionMapper;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;
import com.drstrong.health.datasync.service.ehp.DrHealthPrescriptionService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 推荐处方信息 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@Service
public class DrHealthPrescriptionServiceImpl extends ServiceImpl<DrHealthPrescriptionMapper, DrHealthPrescription> implements DrHealthPrescriptionService {

    @Override
    public DrHealthPrescription selectById(Long recomId) {
        return lambdaQuery().eq(DrHealthPrescription::getId, recomId).one();
    }
}
