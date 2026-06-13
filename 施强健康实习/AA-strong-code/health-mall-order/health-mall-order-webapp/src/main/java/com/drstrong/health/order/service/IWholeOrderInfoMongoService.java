package com.drstrong.health.order.service;

import com.drstrong.health.order.dao.mongodb.WholeOrderInfoMongoDAO;
import com.drstrong.health.order.model.dto.OrderStatusDTO;
import com.drstrong.health.order.model.dto.SubOrdersAndItemsCombineDTO;
import com.drstrong.health.order.model.entity.*;
import com.drstrong.health.order.mq.model.event.OrderInfoToMongoEvent;
import com.google.common.collect.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.stream.Collectors.groupingBy;

/**
 * @ClassName: IWholeOrderInfoMongoService
 * @Author:fant
 * @Description: TODO
 * @Date:Create in 16:41 2021/12/19
 * @version: TODO
 */
@Service
public class IWholeOrderInfoMongoService {

    @Resource
    private WholeOrderInfoMongoDAO wholeOrderInfoMongoDAO;

    public void orderInfoToMongo(OrderInfoToMongoEvent.OrderMongoCombineInfo source) {
        if (null == source || null == source.getOrderDO()) {
            return;
        }
        SubOrdersAndItemsCombineDTO subOrdersAndItemsCombineDTO = source.getSubOrdersAndItemsCombineDTO();
        if(null == subOrdersAndItemsCombineDTO){
            return;
        }
        // 子订单集合
        List<OrderDO> subOrderDOList = subOrdersAndItemsCombineDTO.getSubOrderDOList();
        // 子订单的详细信息
        List<OrderItemDO> orderItemDOList = subOrdersAndItemsCombineDTO.getOrderItemDOList();
        Map<String, List<OrderItemDO>> orderSnAndOrderItemsMap = orderItemDOList.stream().collect(groupingBy(OrderItemDO::getOrderSn));
        // 子订单的处方信息信息
        Map<String, List<OrderItemPrescriptionDO>> itemStrOrderDOMap = Optional.ofNullable(subOrdersAndItemsCombineDTO.getOrderItemPrescriptionList()).orElse(Lists.newArrayList()).stream()
                .collect(groupingBy(orderItemPrescriptionDO -> orderItemPrescriptionDO.getOrderSn() + orderItemPrescriptionDO.getSkuCode()));
        subOrderDOList.forEach(orderDO -> {
            WholeOrderInfoMongoDO wholeOrderInfoMongoDO = new WholeOrderInfoMongoDO();
            List<OrderItemDO> orderItems = orderSnAndOrderItemsMap.get(orderDO.getOrderSn());
            createByOrderEvent(wholeOrderInfoMongoDO, source, orderDO, orderItems, itemStrOrderDOMap);
            wholeOrderInfoMongoDAO.save(wholeOrderInfoMongoDO);
        });
    }

    private void createByOrderEvent(WholeOrderInfoMongoDO wholeOrderInfoMongoDO, OrderInfoToMongoEvent.OrderMongoCombineInfo source, OrderDO orderDO, List<OrderItemDO> orderItems, Map<String, List<OrderItemPrescriptionDO>> itemStrOrderDOMap) {
        WholeOrderInfoMongoDO.OrderMongoDO orderBaseInfo  = new WholeOrderInfoMongoDO.OrderMongoDO();
        BeanUtils.copyProperties(orderDO, orderBaseInfo);
        orderBaseInfo.setRemark(source.getOrderDO().getRemark());


        List<WholeOrderInfoMongoDO.OrderItemMongoDO> orderItemList = Lists.newArrayListWithExpectedSize(orderItems.size());
        for (OrderItemDO orderItemDO : orderItems){
            // 按照 item 详情的纬度封装对象
            itemStrOrderDOMap.getOrDefault(orderItemDO.getOrderSn() + orderItemDO.getSkuCode(), Lists.newArrayList()).forEach(orderItemPrescriptionDO -> {
                WholeOrderInfoMongoDO.OrderItemMongoDO orderItemMongoDO = new WholeOrderInfoMongoDO.OrderItemMongoDO();
                BeanUtils.copyProperties(orderItemDO, orderItemMongoDO);
                orderItemMongoDO.setSkuCode(orderItemPrescriptionDO.getSkuCode());
                orderItemMongoDO.setQuantity(orderItemPrescriptionDO.getQuantity());
                orderItemMongoDO.setBusinessId(orderItemPrescriptionDO.getBusinessId());
                orderItemMongoDO.setPrescriptionSn(orderItemPrescriptionDO.getBusinessSn());
                orderItemList.add(orderItemMongoDO);
            });
        }

        WholeOrderInfoMongoDO.OrderReceiverMongoDO orderReceiverInfoMongo = new WholeOrderInfoMongoDO.OrderReceiverMongoDO();
        BeanUtils.copyProperties(source.getOrderReceiverDO(), orderReceiverInfoMongo);

        List<WholeOrderInfoMongoDO.OrderPrescriptionMongoDO> prescriptionInfoMongoList = Lists.newArrayListWithExpectedSize(source.getOrderPrescriptionDOList().size());

        for (OrderPrescriptionDO orderPrescriptionDO : source.getOrderPrescriptionDOList()) {
            WholeOrderInfoMongoDO.OrderPrescriptionMongoDO orderPrescriptionMongoDO = new WholeOrderInfoMongoDO.OrderPrescriptionMongoDO();
            BeanUtils.copyProperties(orderPrescriptionDO, orderPrescriptionMongoDO);
            prescriptionInfoMongoList.add(orderPrescriptionMongoDO);
        }

        wholeOrderInfoMongoDO.setChangedAt(orderDO.getChangedAt());
        wholeOrderInfoMongoDO.setCreatedAt(orderDO.getCreatedAt());
        wholeOrderInfoMongoDO.setChangedBy(orderDO.getChangedBy());
        wholeOrderInfoMongoDO.setCreatedBy(orderDO.getCreatedBy());
        wholeOrderInfoMongoDO.setDelFlag(false);


        wholeOrderInfoMongoDO.setOrderBaseInfo(orderBaseInfo);
        wholeOrderInfoMongoDO.setOrderItemList(orderItemList);
        wholeOrderInfoMongoDO.setOrderReceiverInfoMongo(orderReceiverInfoMongo);
        wholeOrderInfoMongoDO.setPrescriptionInfoMongoList(prescriptionInfoMongoList);
    }


    /**
     * todo 连续修改可能会导致同步数据的顺序问题,需要改为rocketMq的有序队列消费
     * 先写修改的业务逻辑
     * @param source
     */
    public void orderUpdateToMongo(OrderStatusDTO source){
        if(null == source || CollectionUtils.isEmpty(source.getOrderSns())){
            return;
        }
        //根据orderSn的列表修改wholeOrderInfoMongoDO
        wholeOrderInfoMongoDAO.updateByOrderStatusDTO(source);
    }
}
