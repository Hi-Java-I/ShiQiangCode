package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.dao.mysql.OmsOrderShopCartItemDO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 用户购物车详细信息 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2023-12-20
 */
public interface IOmsOrderShopCartItemService extends IService<OmsOrderShopCartItemDO> {

    /**
     * 根据购物车id获取购物城详情
     * @param cartIds
     * @return
     */
    List<OmsOrderShopCartItemDO> queryByCartIds(Set<Long> cartIds);

    List<OmsOrderShopCartItemDO> queryByCartIdsAndProductType(Set<Long> cartIds, Integer productType);

}
