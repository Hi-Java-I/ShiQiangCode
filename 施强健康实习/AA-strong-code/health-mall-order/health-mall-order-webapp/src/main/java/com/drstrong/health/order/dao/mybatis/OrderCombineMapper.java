package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.drstrong.health.order.dao.mysql.query.OrderCombineQuery;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName: OrderCombineMapper
 * @Author:fant
 * @Description: 合并订单mapper
 * @Date:Create in 17:04 2022/8/5
 * @version: v2.0
 */
public interface OrderCombineMapper extends CustomBaseMapper<OrderCombineDO> {
    List<OrderCombineDO> pageByQuery(IPage<?> page, @Param("orderCombineOrderQuery") OrderCombineQuery orderCombineOrderQuery);

    Long countByUserIdAndStatus(@Param("userId") Long userId, @Param("orderStatus") Integer orderStatus);

    OrderCombineDO selectByOrderSn(@Param("orderSn") String orderSn);

    OrderCombineDO selectByOrderSnAndUserId(@Param("orderSn") String orderSn, @Param("userId") Long userId);

    String selectOrderSnByB2cOrderSn(@Param("b2cOrderSn") String b2cOrderSn);
}
