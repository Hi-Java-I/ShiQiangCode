package com.drstrong.health.order.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.order.config.OrderConfig;
import com.drstrong.health.order.constants.enums.QyWeixinUserEnum;
import com.drstrong.health.order.dao.mysql.OrderDeptDO;
import com.drstrong.health.order.facade.IB2COrderFacade;
import com.drstrong.health.order.model.dto.OrderCombinePayDTO;
import com.drstrong.health.order.model.entity.OrderCombineDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;
import com.drstrong.health.order.model.entity.OrderReceiverDO;
import com.drstrong.health.order.model.order.OrderDeptDTO;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import com.drstrong.health.order.service.*;
import com.drstrong.health.order.utils.NumberUtils;
import com.drstrong.health.order.utils.QiWeiMessageUtil;
import com.drstrong.health.order.utils.RedisKeyUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toMap;

/**
 * @ClassName: B2COrderFacadeImpl
 * @Author:fant
 * @Description: 订单给b2c提供的远程接口
 * @Date:Create in 15:54 2022/1/13
 * @version: v1.0
 */
@Slf4j
@Service
public class B2COrderFacadeImpl implements IB2COrderFacade {

    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderReceiverService orderReceiverService;

	@Resource
	private IOrderDeptService orderDeptService;

	@Resource
	private IOrderCombineService combineService;

	@Resource
	private IOrderInvoiceService orderInvoiceService;

	@Resource
	private OrderConfig orderConfig;

	@Override
	public List<ContainHealthOrderVO> getByHealthIds(List<Long> healthIds) {
		List<ContainHealthOrderVO> resultList = Lists.newArrayList();
		if (CollectionUtils.isEmpty(healthIds)) {
			return resultList;
		}
		List<OrderPrescriptionDO> orderPrescriptionList = null;
		if (CollectionUtils.isEmpty(orderPrescriptionList)) {
			return resultList;
		}
		//根据健康辅助方分组，保留最新的订单信息
		Map<Long, List<OrderPrescriptionDO>> parentOrderSnAndPrescriptionListMap = null;
		Map<String, Long> parentOrderSnAndHealthIdMap = Maps.newHashMap();
		parentOrderSnAndPrescriptionListMap.forEach((healthId, prescriptionList) -> {
			prescriptionList.stream().max(Comparator.comparing(OrderPrescriptionDO::getCreatedAt)).ifPresent(orderPrescriptionDO -> {
			});
		});
		Set<String> orderParentSns = parentOrderSnAndHealthIdMap.keySet();
		//根据父订单编号列表查询包含健康辅助方的子订单列表
		List<OrderDO> containHealthOrderList = orderService.findContainHealthOrders(orderParentSns);
		if (CollectionUtils.isEmpty(containHealthOrderList)) {
			return resultList;
		}
		List<OrderReceiverDO> receiverList = orderReceiverService.findReceiverByOrderSns(orderParentSns);
		Map<String, String> orderSnAndReceiverNameMap = receiverList.stream().collect(toMap(OrderReceiverDO::getOrderSn, OrderReceiverDO::getReceiverName, (k1, k2) -> k1));
		//得到所有的
		containHealthOrderList.forEach(orderDO -> {
			ContainHealthOrderVO containHealthOrderVO = new ContainHealthOrderVO();
			BeanUtils.copyProperties(orderDO, containHealthOrderVO);
			containHealthOrderVO.setProductTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount()));
			containHealthOrderVO.setDeliveryAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getDeliveryAmount()));
			containHealthOrderVO.setPayTotalAmount(NumberUtils.integerCentsToYuanBigDecimal(orderDO.getPayTotalAmount()));
			containHealthOrderVO.setHealthId(parentOrderSnAndHealthIdMap.get(orderDO.getParentOrderSn()));
			containHealthOrderVO.setReceiverName(orderSnAndReceiverNameMap.get(orderDO.getParentOrderSn()));
			resultList.add(containHealthOrderVO);
		});
		return resultList;
	}

	@Override
	@Dlock(prefix = RedisKeyUtils.ORDER_DEPT_LOCK, name = "'saveOrderDept:'+#key", waitTime = 1, leaseTime = 2)
	public void batchSaveOrderDept(List<OrderDeptDTO> orderDeptList, String key) {
		try {
			if (CollectionUtils.isEmpty(orderDeptList)) {
				log.info("保存订单维表数据参数为空!");
				return;
			}
			// 1.防止重复插入
			distinctByOrderSnAndDeptId(orderDeptList);
			// 2.数据保存
			List<OrderDeptDO> orderDepts = BeanUtil.copyToList(orderDeptList, OrderDeptDO.class);
			if (CollectionUtils.isEmpty(orderDepts)) {
				log.info("需要保存的维表数据为空!");
				return;
			}
			List<String> orderSns = orderDeptList.stream().map(OrderDeptDTO::getOrderSn).collect(Collectors.toList());
			Map<String, OrderDO> orderDOMap = orderService.findByOrderSnList(orderSns).stream().collect(toMap(OrderDO::getOrderSn, Function.identity()));
			for (OrderDeptDO orderDept : orderDepts) {
				orderDept.setCreatedAt(Objects.nonNull(orderDOMap.get(orderDept.getOrderSn())) ? DateUtils.localDateTimeToDate(orderDOMap.get(orderDept.getOrderSn()).getCreatedAt()) : orderDept.getCreatedAt());
			}
			orderDeptService.saveBatch(orderDepts);
		} catch (Exception e) {
			Set<OrderDeptDTO> orderSns = orderDeptList.stream().collect(Collectors.toSet());
			log.error("invoke B2COrderFacadeImpl.batchSaveOrderDept error,orderSns:{}", orderSns, e);
			QiWeiMessageUtil.send(Lists.newArrayList(QyWeixinUserEnum.ALL.getCode()), "订单维表数据保存失败,订单编号:" + orderSns, orderConfig.getOrderRobot());
			throw new BusinessException(e.getMessage());
		}
	}

	/**
	 * 根据订单编号和部门 id 去重
	 */
	private void distinctByOrderSnAndDeptId(List<OrderDeptDTO> orderDeptList) {
		Set<String> orderSnSet = Sets.newHashSet();
		Set<Long> deptIdSet = Sets.newHashSet();
		orderDeptList.forEach(orderDeptDTO -> {
			orderSnSet.add(orderDeptDTO.getOrderSn());
			deptIdSet.add(orderDeptDTO.getDeptId());
		});
		Set<String> uniqueKeySets = orderDeptService.queryByOrderSnListAndDeptIds(orderSnSet, deptIdSet).stream()
				.map(dto -> dto.getOrderSn() + dto.getDeptId() + dto.getDoctorType()).collect(Collectors.toSet());
		orderDeptList.removeIf(orderDeptDTO -> uniqueKeySets.contains(orderDeptDTO.getOrderSn() + orderDeptDTO.getDeptId() + orderDeptDTO.getDoctorType()));
		orderDeptList.removeIf(orderDeptDTO -> null == orderDeptDTO.getDoctorId() || 0L == orderDeptDTO.getDoctorId());
	}

	@Override
	public OrderCombinePayDTO getOrderCombinePayDTO(String orderSn) {
		OrderCombinePayDTO combinePayDTO = new OrderCombinePayDTO();
		//如传入的b2c自订单 则通过切割订单号获取 父订单sn
		if (orderSn.contains("-") ){
			orderSn = orderSn.substring(0, orderSn.lastIndexOf("-"));
		}
		OrderCombineDO combineDO = combineService.getByB2cSn(orderSn);
		if (combineDO == null) {
			return null;
		}
		BeanUtil.copyProperties(combineDO,combinePayDTO);
		return combinePayDTO;
	}

	@Override
	public NuonuoResponse nuonuoInvoiceCallback(InvoiceCallbackRequest request) {
		return orderInvoiceService.invoiceCallback(request);
	}
}
