package com.drstrong.health.datasync.dao.mybatis.mall.order;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.order.entity.OrderItemPrescriptionDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单明细扩展表：子订单中order与处方的关联表
 * </p>
 */
@DS(DsName.MALL_ORDER)
public interface OrderItemPrescriptionMapper extends BaseMapper<OrderItemPrescriptionDO> {
	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);
}
