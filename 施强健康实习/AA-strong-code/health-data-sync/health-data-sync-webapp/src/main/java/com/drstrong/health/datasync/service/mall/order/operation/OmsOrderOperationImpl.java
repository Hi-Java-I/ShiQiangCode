package com.drstrong.health.datasync.service.mall.order.operation;

import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.mall.order.entity.OmsOrderDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.drstrong.health.datasync.service.mall.order.OrderDataProcessService;
import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.fasterxml.jackson.core.type.TypeReference;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class OmsOrderOperationImpl implements ICanalDataOperation<OmsOrderDO> {

    @Resource
    private IOmsOrderService omsOrderService;

    @Resource
    OrderDataProcessService orderDataProcessService;

    @Override
    public String operationTableName() {
        return "oms_order";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_DATA_SYNC;
    }

    @Override
    public List<OmsOrderDO> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<OmsOrderDO>>() {
        });
    }

    @Override
    public void doInsert(List<OmsOrderDO> data) {
        data.forEach(order -> {
            if (!OrderTypeEnum.isChineseMedicineType(order.getOrderType())) {
                log.info("当前订单不是中药订单或协定方订单，不需要同步到新mongo表");
                return;
            }
            orderDataProcessService.syncOrderInfoMongoDO(Lists.newArrayList(order.getOrderSn()));
            // 修复历史中药订单 oms_order_item.business_id
            orderDataProcessService.syncChineseOrderItemBusinessId(order.getOrderSn());
        });
    }

    @Override
    public void doUpdate(List<OmsOrderDO> data) {
        this.doInsert(data);
    }

    @Override
    public void doDelete(List<OmsOrderDO> data) {

    }

}
