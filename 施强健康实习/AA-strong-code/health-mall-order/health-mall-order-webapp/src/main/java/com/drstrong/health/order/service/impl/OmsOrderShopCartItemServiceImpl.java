package com.drstrong.health.order.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.order.dao.mybatis.OmsOrderShopCartItemMapper;
import com.drstrong.health.order.dao.mysql.OmsOrderShopCartItemDO;
import com.drstrong.health.order.service.IOmsOrderShopCartItemService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户购物车详细信息 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2023-12-20
 */
@Service
@Slf4j
public class OmsOrderShopCartItemServiceImpl extends ServiceImpl<OmsOrderShopCartItemMapper, OmsOrderShopCartItemDO> implements IOmsOrderShopCartItemService {

    @Override
    public List<OmsOrderShopCartItemDO> queryByCartIds(Set<Long> cartIds) {
        if (CollUtil.isEmpty(cartIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderShopCartItemDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderShopCartItemDO::getDelFlag, YesNoEnum.NO.getValue())
                .in(OmsOrderShopCartItemDO::getCartId, cartIds);
        return super.list(queryWrapper);
    }

    @Override
    public List<OmsOrderShopCartItemDO> queryByCartIdsAndProductType(Set<Long> cartIds, Integer productType) {
        if (CollUtil.isEmpty(cartIds)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<OmsOrderShopCartItemDO> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(OmsOrderShopCartItemDO::getDelFlag, YesNoEnum.NO.getValue())
                .eq(OmsOrderShopCartItemDO::getProductType, productType)
                .in(OmsOrderShopCartItemDO::getCartId, cartIds);
        return super.list(queryWrapper);
    }
}
