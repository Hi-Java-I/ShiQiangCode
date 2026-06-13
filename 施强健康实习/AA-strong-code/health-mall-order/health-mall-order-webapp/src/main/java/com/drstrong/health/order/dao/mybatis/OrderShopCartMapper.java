package com.drstrong.health.order.dao.mybatis;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.drstrong.health.order.dao.mysql.OrderShopCartDO;
import com.drstrong.health.order.model.request.cart.CartInfoRequest;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * 购物车
 *
 * @author liuqiuyi
 * @date 2021/12/21 17:03
 */
public interface OrderShopCartMapper extends BaseMapper<OrderShopCartDO> {

	int updateDelFlag(@Param("shopCartIdList") Set<Long> shopCartIdList, @Param("userId") Long userId, @Param("code") Integer code);

	int updateDelFlagByRecomId(@Param("recomId") Long recomId);

	int updateDelFlagByPrescription(@Param("prescriptionIds") Set<Long> prescriptionIds, @Param("code") Integer code);

	/**
	 * 批量插入
	 *
	 * @author liuqiuyi
	 * @date 2023/10/24 15:05
	 */
	int batchInsert(@Param("items") List<OrderShopCartDO> orderShopCartDOList);

	List<OrderShopCartDO> getCartInfo(@Param("cartInfoRequest") CartInfoRequest cartInfoRequest);

	List<OrderShopCartDO> selectCartList(@Param("prescriptionIdList") List<Long> prescriptionIdList, @Param("prescriptionType") Integer prescriptionType);

	List<OrderShopCartDO> queryUserCanByItem(@Param("userId") Long userId, @Param("cartIds") Set<Long> cartIds);
}
