package com.drstrong.health.order.service.impl;

import cn.strong.mybatis.plus.extend.CustomServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.dao.mybatis.OrderDeptMapper;
import com.drstrong.health.order.dao.mysql.OrderDeptDO;
import com.drstrong.health.order.service.IOrderDeptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @ClassName: OrderDeptServiceImpl
 * @Author:fant
 * @Description: 订单部门维表服务实现类
 * @Date:Create in 17:22 2022/8/24
 * @version: v2.0
 */
@Slf4j
@Service
public class OrderDeptServiceImpl extends CustomServiceImpl<OrderDeptMapper, OrderDeptDO> implements IOrderDeptService {
	@Resource
	OrderDeptMapper orderDeptMapper;

	/**
	 * 根据 id 批量逻辑删除
	 *
	 * @param ids 主键 id 集合
	 * @author liuqiuyi
	 * @date 2022/9/26 10:39
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteByIds(List<Long> ids, String changedBy) {
		if (CollectionUtils.isEmpty(ids) || StringUtils.isEmpty(changedBy)) {
			throw new BusinessException("参数不能为空!");
		}
		orderDeptMapper.deleteByIds(ids, changedBy);
	}

	/**
	 * 根据订单号批量逻辑删除
	 *
	 * @param orderSns
	 * @param changedBy
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void deleteByOrderSns(List<String> orderSns, String changedBy, Integer doctorType) {
		if (CollectionUtils.isEmpty(orderSns) || StringUtils.isEmpty(changedBy) || Objects.isNull(doctorType)) {
			throw new BusinessException("参数不能为空!");
		}
		orderDeptMapper.deleteByOrderSns(orderSns, changedBy, doctorType);
	}

	/**
	 * 根据订单编号集合和部门 id 集合,获取维表信息
	 *
	 * @param orderSns 订单编号集合
	 * @param deptIds  部门 id 集合
	 * @return 维表信息
	 * @author liuqiuyi
	 * @date 2022/10/10 10:53
	 */
	@Override
	public List<OrderDeptDO> queryByOrderSnListAndDeptIds(Set<String> orderSns, Set<Long> deptIds) {
		if (CollectionUtils.isEmpty(orderSns) || CollectionUtils.isEmpty(deptIds)) {
			throw new BusinessException("参数不能为空!");
		}
		LambdaQueryWrapper<OrderDeptDO> queryWrapper = new LambdaQueryWrapper<OrderDeptDO>()
				.in(OrderDeptDO::getOrderSn, orderSns)
				.in(OrderDeptDO::getDeptId, deptIds)
				.eq(OrderDeptDO::getDelFlag, DelFlagEnum.NO.getValue());
		return list(queryWrapper);
	}
}
