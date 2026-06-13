package com.drstrong.health.order.facade.impl;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.order.dao.mybatis.OrderDeptMapper;
import com.drstrong.health.order.facade.IOrderDeptFacade;
import com.drstrong.health.order.model.response.dept.OrderDeptResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: liuyi
 * @CreateTime: 2024-08-29
 * @Description: 订单组织架构
 * @Version: 1.0
 */
@Service
@Slf4j
public class OrderDeptFacadeImpl implements IOrderDeptFacade {

    @Resource
    private OrderDeptMapper orderDeptMapper;

    @Override
    public List<OrderDeptResponse> getOrderDeptRelationByOrderSns(Collection<String> orderSns) {
        List<OrderDeptResponse> orderDeptList = orderDeptMapper.findByOrderSn((List<String>) orderSns);
        Map<String, List<OrderDeptResponse>> collect =
                orderDeptList.stream().collect(Collectors.groupingBy(OrderDeptResponse::getOrderSn));
        List<OrderDeptResponse> orderDeptResponses = new ArrayList<>();
        collect.forEach((orderSn, list) -> {
            if (list.size() > 2) {
                OrderDeptResponse orderDeptResponse = list.get(0);
                String deptIdStr = StrUtil.isNotBlank(orderDeptResponse.getContent())? orderDeptResponse.getContent().split(",")[0] : "";
                String deptIdStr2 = StrUtil.isNotBlank(orderDeptResponse.getContent())? orderDeptResponse.getContent().split(",")[1] : "";
                Long deptId = StrUtil.isNotBlank(deptIdStr)? Long.valueOf(deptIdStr) : null;
                Long deptId2 = StrUtil.isNotBlank(deptIdStr2)? Long.valueOf(deptIdStr2) : null;
                orderDeptResponse.setDeptNameRegion1(orderDeptResponse.getDeptName());
                if (deptId != null) {
                    list.stream().filter(item -> deptId.equals(item.getDeptId())).findFirst().ifPresent(item -> {
                        orderDeptResponse.setDeptNameRegion2(item.getDeptName());
                    });
                }
                if (deptId2 != null) {
                    list.stream().filter(item -> deptId2.equals(item.getDeptId())).findFirst().ifPresent(item -> {
                        orderDeptResponse.setDeptNameRegion3(item.getDeptName());
                    });
                }
                orderDeptResponses.add(orderDeptResponse);
            }
        });
        return orderDeptResponses;
    }
}
