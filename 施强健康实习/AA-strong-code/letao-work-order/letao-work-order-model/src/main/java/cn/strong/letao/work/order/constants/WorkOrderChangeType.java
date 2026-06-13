package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单信息变更类型
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/21 19:27.
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("工单信息变更类型")
public enum WorkOrderChangeType implements BaseCode<Integer, String> {
    STATE(1, "状态变更"),
    BELONG_USER(2, "所属用户变更"),
    ;

    private final Integer code;
    private final String name;
}
