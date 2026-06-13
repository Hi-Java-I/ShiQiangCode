package com.drstrong.health.datasync.dao.mybatis.mall.order;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderShopCartItemDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author liuqiuyi
 * @date 2024/2/5 14:18
 */
@Mapper
@DS(DsName.MALL_ORDER)
public interface OrderShopCartItemMapper extends BaseMapper<OmsOrderShopCartItemDO> {
}
