package com.drstrong.health.datasync.dao.mybatis.mall.order;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderInvoiceDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 订单电子发票相关mapper
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-25
 */
public interface OmsOrderInvoiceMapper extends BaseMapper<OmsOrderInvoiceDO> {

	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);
}
