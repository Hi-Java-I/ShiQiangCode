package com.drstrong.health.datasync.service.mall.order.operation;

import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderItemDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.order.OrderDataProcessService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 修复订单明细后台分类ID信息
 */
@Slf4j
@Service
public class FixOrderCategoryIdOperationImpl implements ICanalDataOperation<OmsOrderItemDO> {

    @Resource
    private OrderDataProcessService orderDataProcessService;

    @Override
    public String operationTableName() {
        return "oms_order_item";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_FIX_ORDER_CATEGORY;
    }

    @Override
    public List<OmsOrderItemDO> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<OmsOrderItemDO>>() {
        });
    }

    @Override
    public void doInsert(List<OmsOrderItemDO> data) {
        data.forEach(orderItemDO -> {
            orderDataProcessService.fixOrderCategoryId(orderItemDO.getId());
        });
    }

    @Override
    public void doUpdate(List<OmsOrderItemDO> data) {
        doInsert(data);
    }

    @Override
    public void doDelete(List<OmsOrderItemDO> data) {

    }

}
