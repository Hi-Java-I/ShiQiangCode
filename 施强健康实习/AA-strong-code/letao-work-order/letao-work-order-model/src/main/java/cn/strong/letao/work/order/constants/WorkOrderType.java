package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.Getter;

/**
 * 工单类型
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/11 10:54.
 */
@Getter
@ConfigMappingName("工单类型")
public enum WorkOrderType implements BaseCode<Integer, String> {
    CUSTOM(999, "自定义工单", 999, "自定义工单"),
    BD_REPLY(1001, "回复工单", 1001, "医助系统工单ID"),
    DA_FOLLOW(1002, "跟进工单", BD_REPLY.relateType, BD_REPLY.relateTypeName, BD_REPLY),
    BD_MANAGER_CC(1003, "抄送工单", BD_REPLY.relateType, BD_REPLY.relateTypeName, BD_REPLY),

    SCHEDULE(2000, "项目", 2000, "项目"),
    CUSTOM_TASK(3000, "自定义任务", 3000, "自定义任务"),
    AGENT(1004,"代办工单",1004,"代办工单")
    ;
    private final Integer code;
    private final String name;

    private final Integer relateType;

    private final String relateTypeName;
    private WorkOrderType parent;

    WorkOrderType(Integer code, String name, Integer relateType, String relateTypeName) {
        this.code = code;
        this.name = name;
        this.relateType = relateType;
        this.relateTypeName = relateTypeName;
    }

    WorkOrderType(Integer code, String name, Integer relateType, String relateTypeName, WorkOrderType parent) {
        this.code = code;
        this.name = name;
        this.relateType = relateType;
        this.relateTypeName = relateTypeName;
        this.parent = parent;
    }
}
