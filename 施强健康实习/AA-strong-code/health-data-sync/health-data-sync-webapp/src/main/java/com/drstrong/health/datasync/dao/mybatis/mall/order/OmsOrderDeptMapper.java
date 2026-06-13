package com.drstrong.health.datasync.dao.mybatis.mall.order;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDeptDO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName: OrderDeptMapper
 * @Author:fant
 * @Description: 商城订单维表
 * @Date:Create in 11:03 2022/8/24
 * @version: v2.0
 */
public interface OmsOrderDeptMapper extends BaseMapper<OmsOrderDeptDO> {

	void batchUpdateDelFlagByIds(@Param("orderSnList") List<String> orderSnList, @Param("delFlag") Integer delFlag);

	void deleteData(@Param("orderSnList") List<String> orderSnList);
}
