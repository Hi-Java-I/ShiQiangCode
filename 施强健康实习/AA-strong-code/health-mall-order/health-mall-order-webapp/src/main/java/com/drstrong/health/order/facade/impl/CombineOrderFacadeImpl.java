package com.drstrong.health.order.facade.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.order.dao.mysql.query.OrderQuery;
import com.drstrong.health.order.facade.ICombineOrderFacade;
import com.drstrong.health.order.facade.IMyOrderFacade;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.vo.MyOrderVO;
import com.drstrong.health.order.service.IOrderItemService;
import com.drstrong.health.order.service.IOrderService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/8/9 19:45
 */
@Service
@Slf4j
public class CombineOrderFacadeImpl implements ICombineOrderFacade {
    @Resource
    private IOrderService orderService;

    @Resource
    private IOrderItemService orderItemService;

    @Resource
    private IMyOrderFacade myOrderFacade;

    @Override
    public List<MyOrderVO> getSubOrderPage(OrderQuery orderQuery, Page<?> page) {
        Ensure.that(orderQuery).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        if (OrderTypeEnum.isChineseMedicineType(orderQuery.getOrderType())) {
            orderQuery.setOrderTypeList(Arrays.asList(OrderTypeEnum.CHINESE_MEDICINE_TYPE.getCode(), OrderTypeEnum.AGREEMENT_PRESCRIPTION_TYPE.getCode()));
        } else {
            orderQuery.setOrderTypeList(Collections.singletonList(orderQuery.getOrderType()));
        }
        orderQuery.setOrderType(null);
        log.info("MyOrderFacadeImpl.getSubOrderList start,orderStatus:{},page:{}", orderQuery.getOrderStatus(), page);
        List<MyOrderVO> resultList = Lists.newArrayList();
        List<OrderDO> records = orderService.findSubOrderByPage(orderQuery, page);
        if (CollectionUtils.isEmpty(records)) {
            return Lists.newArrayList();
        }
        Map<String, List<OrderItemDO>> orderSnAndOrderItemListMap = orderItemService.getOrderSnAndOrderItemListMap(records);
        myOrderFacade.getSubOtherList(resultList, orderSnAndOrderItemListMap, records);
        log.info("MyOrderFacadeImpl.getSubOrderList end,result:{}", resultList);
        return resultList;
    }
}
