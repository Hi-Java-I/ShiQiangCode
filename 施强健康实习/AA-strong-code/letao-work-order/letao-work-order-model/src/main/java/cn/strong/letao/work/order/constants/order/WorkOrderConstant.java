package cn.strong.letao.work.order.constants.order;

import cn.strong.letao.work.order.constants.WorkOrderSource;

import java.util.Arrays;
import java.util.List;

/**
 * 工单常量类
 *
 * @author Mars
 * @date 2024/1/25 15:36
 */
public class WorkOrderConstant {
    private WorkOrderConstant() {}

    public static final List<Integer> WORK_ORDER_SOURCES = Arrays.asList(WorkOrderSource.SYSTEM.getCode(), WorkOrderSource.USER.getCode());
}
