package com.drstrong.health.order.facade.price;

import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.model.old.prescription.RecommendDetailVO;

import java.util.List;

/**
 * 价格中心，用于各种场景计算价格
 *
 * @author liuqiuyi
 * @date 2023/8/28 17:05
 */
public interface PriceCenterFacade {

    /**
     * 根据传入的处方信息，对价格进行统一的计算
     * <p/> 遵循以下原则：1、中药、西药和健康用品取最新价格  2、如果有进行中满足条件的套餐，则优先取套餐中的单价
     *
     * @author liuqiuyi
     * @date 2023/8/28 17:07
     */
    void setRecommendLastPriceAndCartId(RecommendDetailVO recommendDetailVO, List<OrderShopCartDO> orderShopCartDOList);
}
