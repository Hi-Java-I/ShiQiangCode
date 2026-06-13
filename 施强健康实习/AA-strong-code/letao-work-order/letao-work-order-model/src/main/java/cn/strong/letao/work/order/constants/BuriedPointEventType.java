package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 埋点事件枚举
 *
 * @Author: zsy
 * @Date: 2024/8/6 14:10
 */
@AllArgsConstructor
@Getter
public enum BuriedPointEventType implements BaseCode<String, String> {
    WORK_ORDER_GENERATE("workOrderGenerate", "工单生成"),
    WORK_ORDER_UNPROCESSED_ALLOCATION("workOrderUnprocessedAllocation", "工单未处理分配"),
    WORK_ORDER_HANDLE("workOrderHandle", "工单处理"),
    WORK_ORDER_AUTO_COMPLETE_EVENT("workOrderAutoCompleteEvent", "工单自动完成"),
    WORK_ORDER_ROLLBACK("workOrderRollback", "工单回滚"),
    WORK_ORDER_ROLLBACK_ALLOCATION("workOrderRollbackAllocation", "工单回滚再分配"),
    WORK_ORDER_INVALID_EVENT("workOrderInvalidEvent", "工单失效"),
    WORK_ORDER_COMPLETE_EVENT("workOrderCompleteEvent", "工单完成"),
    WORK_ORDER_TRANSFER("workOrderTransfer", "工单转交"),
    WORK_ORDER_EXPIRE_EVENT("workOrderExpireEvent", "工单过期"),
    ;

    private final String code;
    private final String name;

}
