package com.drstrong.health.datasync.service.mall.order.operation;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.Order;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.order.IOmsOrderService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class OrderOperationImpl implements ICanalDataOperation<Order> {

    @Resource
    private IOmsOrderService omsOrderService;

    @Override
    public String operationTableName() {
        return "e_order";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.MALL_DATA_SYNC;
    }

    @Override
    public List<Order> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<Order>>() {
        });
    }

    @Override
    public void doInsert(List<Order> data) {
        data.forEach(order -> omsOrderService.syncOmsOrderInfo(order.getId()));
    }

    @Override
    public void doUpdate(List<Order> data) {
        this.doInsert(data);
    }

    @Override
    public void doDelete(List<Order> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
