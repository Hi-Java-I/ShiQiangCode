package com.drstrong.health.order.bussiness;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.order.constants.enums.OrderStatusEnum;
import com.drstrong.health.order.dao.mysql.OrderOperateHistoryDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.service.IOrderOperateHistoryService;
import com.drstrong.health.order.service.IOrderService;
import com.drstrong.health.order.utils.TransactionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

/**
 * @author Mars
 * @description
 * @createDate 2021/12/30 19:41
 */
@Slf4j
@SpringBootTest
class DepositBussinessServiceTest {

    @Autowired
    private TransactionUtil transactionUtil;

    @Autowired
    private IOrderOperateHistoryService orderOperateHistoryService;

    @Autowired
    private IOrderService orderService;

    @Test
    void testTransaction() {
        transactionUtil.transactWithoutResult(s -> doTransaction());
    }

    private void doTransaction() {
        // 保存订单日志
        OrderOperateHistoryDO orderOperateHistoryDO = new OrderOperateHistoryDO()
                .setOrderSn("888888")
                .setOperateType(2) // 操作人：0：用户；2：系统；3：后台管理员
                .setOperateUserId(0L)
                .setContent("事务测试")
                .setBeforeOrderStatus(OrderStatusEnum.WAIT_DELIVER.getCode())
                .setBeforeOrderSubStatus(OrderStatusEnum.WAIT_DELIVER_SUB_PUSH_SUCCEED.getCode())
                .setAfterOrderStatus(OrderStatusEnum.WAIT_RECEIVING.getCode())
                .setAfterOrderSubStatus(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode())
                .setRemark(StringUtils.EMPTY)
                .setCreatedAt(LocalDateTime.now())
                .setCreatedBy(0L)
                .setChangedAt(LocalDateTime.now())
                .setChangedBy(0L)
                .setDelFlag(Boolean.FALSE);
        if (orderOperateHistoryService.save(orderOperateHistoryDO)) {
            log.info("保存订单操作日志成功，模拟出现异常");
            throw new BusinessException("事务异常");
        }

        // 更新订单状态为“待收货”
        OrderDO orderDO = new OrderDO();
//                .setUserId(888888L)
//                .setDeliveryTime(LocalDateTime.now())
//                .setOrderStatus(OrderStatusEnum.WAIT_RECEIVING.getCode())
//                .setOrderSubStatus(OrderStatusEnum.WAIT_RECEIVING_SUB_HAS_LOGISTICS.getCode())
//                .setChangedAt(LocalDateTime.now())
//                .setChangedBy(0L);
        orderService.save(orderDO);

    }

}