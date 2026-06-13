package com.drstrong.health.datasync.service.mall.order.operation;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.OrderDeptDO;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.mall.order.IOrderDeptService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * bs_order_dept 表迁移的处理类
 *
 * @author liuqiuyi
 * @date 2022/11/11 10:38
 */
@Slf4j
@Service
public class OrderDeptCanalOperationImpl implements ICanalDataOperation<OrderDeptDO> {

    @Resource
    private IOrderDeptService orderDeptService;

    @Override
    public String operationTableName() {
        return "bs_order_dept";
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
    public List<OrderDeptDO> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<OrderDeptDO>>() {
        });
    }

    @Override
    public void doInsert(List<OrderDeptDO> data) {
        data.forEach(orderDeptDTO -> orderDeptService.syncOmsOrderDeptInfo(orderDeptDTO.getId()));
    }

    @Override
    public void doUpdate(List<OrderDeptDO> data) {
        this.doInsert(data);
    }

    @Override
    public void doDelete(List<OrderDeptDO> data) {
        log.error("暂不执行 delete 操作,入参为:{}", JSONUtil.toJsonStr(data));
    }
}
