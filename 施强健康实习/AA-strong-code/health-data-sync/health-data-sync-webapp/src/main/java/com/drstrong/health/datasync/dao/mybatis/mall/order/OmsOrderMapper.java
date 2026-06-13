package com.drstrong.health.datasync.dao.mybatis.mall.order;


import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2022/11/11 15:36
 */
@DS(DsName.MALL_ORDER)
public interface OmsOrderMapper extends BaseMapper<OmsOrderDO> {
	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);

	Set<String> queryNeedSyncSkuCode();

	Map<Long, Long> queryWillQuantity(@Param("skuCode") String skuCode);

	Map<Long, Long> queryTakeUpQuantity(@Param("skuCode") String skuCode);
}
