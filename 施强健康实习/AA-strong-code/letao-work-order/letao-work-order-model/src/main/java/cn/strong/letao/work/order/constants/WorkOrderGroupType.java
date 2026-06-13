package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/8/2 11:29.
 */
@Getter
@AllArgsConstructor
@ConfigMappingName("工单分组类型")
public enum WorkOrderGroupType implements BaseCode<Integer, String> {
    HUIHUI_PRIVATE_CHAT_SESSION_ID(1, "茴茴私聊工单业务的sessionId"),
    ;

    private final Integer code;
    private final String name;
}

