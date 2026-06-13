package com.drstrong.health.datasync.dao.mybatis.mall.order;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OrderPrescriptionDO;
import org.apache.ibatis.annotations.Param;

import java.util.Set;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表 Mapper 接口
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface OrderPrescriptionMapper extends BaseMapper<OrderPrescriptionDO> {

	void batchUpdateDelFlagByIds(@Param("parentOrderSnList") Set<String> parentOrderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("parentOrderSnList") Set<String> parentOrderSnList);
}
