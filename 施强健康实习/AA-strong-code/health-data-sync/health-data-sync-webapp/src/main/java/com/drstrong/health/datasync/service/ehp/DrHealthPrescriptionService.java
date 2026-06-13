package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.DrHealthPrescription;

/**
 * <p>
 * 用药推荐 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-03
 */
public interface DrHealthPrescriptionService extends IService<DrHealthPrescription> {

    DrHealthPrescription selectById(Long recomId);
}
