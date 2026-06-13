package com.drstrong.health.datasync.dao.mybatis.mall.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderOperateHistoryDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单历史操作记录表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface OrderOperateHistoryMapper extends BaseMapper<OrderOperateHistoryDO> {

	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);
}
