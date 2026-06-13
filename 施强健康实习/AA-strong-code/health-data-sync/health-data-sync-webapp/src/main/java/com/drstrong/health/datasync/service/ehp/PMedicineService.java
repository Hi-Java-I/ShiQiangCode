package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.PMedicine;

/**
 * <p>
 * 药品表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface PMedicineService extends IService<PMedicine> {

    /**
     * 根据productId查询西药信息
     *
     * @author liuqiuyi
     * @date 2024/1/29 14:54
     */
    PMedicine queryByProductId(Long productId);
}
