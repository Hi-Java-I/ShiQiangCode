package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单来源
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 16:25.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("工单来源")
public enum WorkOrderSource implements BaseCode<Integer, String> {

    SYSTEM(1, "系统"),
    USER(2, "个人"),
    TASK(3, "任务");

    private final Integer code;
    private final String name;
}
