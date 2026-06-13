package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import com.google.common.collect.Sets;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Set;

/**
 * 工单状态
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/11 11:03.
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("工单状态")
public enum WorkOrderState implements BaseCode<Integer, String> {
    DELETED(-1, "已删除"),
    INIT(0, "初始化"),
    TO_BE_ALLOCATE(1,"待分配"),
    TO_BE_APPROVE(98,"待审核"),
    TO_BE_CONFIRM(99,"待确认"),
    PENDING(100, "待处理"),
    DOING(101,"处理中"),
    FINISHED(200, "已完成"),
    EXPIRED(300, "已过期"),
    INVALID(400, "已失效"),
    REVOKE(500, "已撤回"),
    DENY(600, "已拒绝"),
    ;
    private final Integer code;
    private final String name;

    /**
     * 工单已结束状态集合
     */
    public static final Set<WorkOrderState> END_STATES = Sets.newHashSet(FINISHED, INVALID);

    /**
     * 是否已结束状态
     *
     * @param code 状态码
     * @return 是否已结束状态
     */
    public static boolean isEnd(Integer code) {
        for (WorkOrderState state : END_STATES) {
            if (state.getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }
}
