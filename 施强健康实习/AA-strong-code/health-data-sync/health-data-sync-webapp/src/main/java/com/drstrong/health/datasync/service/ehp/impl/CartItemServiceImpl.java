package com.drstrong.health.datasync.service.ehp.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.dao.mybatis.ehp.CartItemMapper;
import com.drstrong.health.datasync.model.ehp.entity.CartItemEntity;
import com.drstrong.health.datasync.service.ehp.CartItemService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2024/2/1 14:58
 */
@Slf4j
@Service
public class CartItemServiceImpl extends ServiceImpl<CartItemMapper, CartItemEntity> implements CartItemService {

    /**
     * 根据 id 查询最新数据
     *
     * @param id
     * @author liuqiuyi
     * @date 2024/2/5 14:29
     */
    @Override
    public CartItemEntity queryById(Long id) {
        if (Objects.isNull(id)) {
            return null;
        }
        return lambdaQuery().eq(CartItemEntity::getId, id).one();
    }
}
