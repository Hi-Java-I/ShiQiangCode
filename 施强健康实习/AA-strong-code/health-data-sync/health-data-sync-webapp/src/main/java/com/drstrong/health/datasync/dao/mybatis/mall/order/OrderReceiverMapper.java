package com.drstrong.health.datasync.dao.mybatis.mall.order;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderReceiverDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单扩展表：收货人信息存储 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface OrderReceiverMapper extends BaseMapper<OrderReceiverDO> {

	void batchUpdateDelFlagByIds(@Param("parentOrderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("parentOrderSnList") List<String> orderSnList);
}
