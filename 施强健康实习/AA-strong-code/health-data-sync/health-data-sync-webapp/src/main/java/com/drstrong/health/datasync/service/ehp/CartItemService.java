package com.drstrong.health.datasync.service.ehp;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.datasync.model.ehp.entity.CartItemEntity;

/**
 * @author mybatis plus generator
 * @since 2022-11-10
 */
public interface CartItemService extends IService<CartItemEntity> {
    /**
     * 根据 id 查询最新数据
     *
     * @author liuqiuyi
     * @date 2024/2/5 14:29
     */
    CartItemEntity queryById(Long id);
}
