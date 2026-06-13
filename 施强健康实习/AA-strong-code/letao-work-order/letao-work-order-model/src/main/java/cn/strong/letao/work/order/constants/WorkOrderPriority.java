package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单优先级
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 13:38.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("工单优先级")
public enum WorkOrderPriority implements BaseCode<Integer, String> {
    LOW(10, "低"),
    NORMAL(20, "中"),
    HIGH(30, "高");

    private final Integer code;
    private final String name;
}
