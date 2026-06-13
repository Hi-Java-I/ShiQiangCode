package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.drstrong.health.order.dao.mysql.OrderDeptDO;
import com.drstrong.health.order.model.response.dept.OrderDeptResponse;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName: OrderDeptMapper
 * @Author:fant
 * @Description: 商城订单维表
 * @Date:Create in 11:03 2022/8/24
 * @version: v2.0
 */
public interface OrderDeptMapper extends CustomBaseMapper<OrderDeptDO> {
	/**
	 * 根据 id 批量逻辑删除
	 *
	 * @author liuqiuyi
	 * @date 2022/9/26 10:40
	 */
	Integer deleteByIds(@Param("ids") List<Long> ids, @Param("changedBy") String changedBy);

	Integer deleteByOrderSns(@Param("orderSns") List<String> orderSns, @Param("changedBy") String changedBy, @Param("doctorType") Integer doctorType);

    /**
     * 根据 orderSn 查找层级
     * @author liuyi
     * @create 2024/8/29
     * @version 1.0
     * @param[1] orderSn
     * @return List<OrderDeptResponse>
     */
    List<OrderDeptResponse> findByOrderSn(@Param("orderSns") List<String> orderSns);
}
