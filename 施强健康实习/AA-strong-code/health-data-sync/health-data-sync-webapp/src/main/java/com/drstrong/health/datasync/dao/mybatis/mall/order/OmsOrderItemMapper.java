package com.drstrong.health.datasync.dao.mybatis.mall.order;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@DS(DsName.MALL_ORDER)
public interface OmsOrderItemMapper extends BaseMapper<OmsOrderItemDO> {
	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);

	void updateBackstageCategoryId(@Param("skuCodeList") List<String> skuCodeList, @Param("backstageCategoryId") Long backstageCategoryId);
}
