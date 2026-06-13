package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.dao.mysql.OrderDeptDO;

import java.util.List;
import java.util.Set;

/**
 * @ClassName: IOrderDeptService
 * @Author:fant
 * @Description: 订单部门维表服务
 * @Date:Create in 17:21 2022/8/24
 * @version: v2.0
 */
public interface IOrderDeptService extends IService<OrderDeptDO> {

	/**
	 * 根据 id 批量逻辑删除
	 *
	 * @param ids 主键 id 集合
	 * @author liuqiuyi
	 * @date 2022/9/26 10:39
	 */
	void deleteByIds(List<Long> ids, String changedBy);

	/**
	 * 根据订单编号集合和部门 id 集合,获取维表信息
	 *
	 * @param deptIds 部门 id 集合
	 * @param orderSns 订单编号集合
	 * @return 维表信息
	 * @author liuqiuyi
	 * @date 2022/10/10 10:53
	 */
	List<OrderDeptDO> queryByOrderSnListAndDeptIds(Set<String> orderSns, Set<Long> deptIds);

	void deleteByOrderSns(List<String> orderSns, String changedBy, Integer doctorType);
}
