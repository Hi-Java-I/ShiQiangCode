package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户查询工单类型
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/12 17:28.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("用户查询工单类型")
public enum WorkOrderUserSelectType implements BaseCode<Integer, String> {
    PENDING(1, "待处理"),
    FINISHED(2, "已完成"),
    CC(3, "抄送"),
    ;
    private final Integer code;
    private final String name;
}
