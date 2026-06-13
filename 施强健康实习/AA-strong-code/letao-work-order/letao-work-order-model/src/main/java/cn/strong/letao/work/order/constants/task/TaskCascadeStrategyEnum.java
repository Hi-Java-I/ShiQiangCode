package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务参与人类型枚举
 *
 * @author Mars
 * @date 2023/3/30 13:39
 */
@AllArgsConstructor
@Getter
public enum TaskCascadeStrategyEnum implements BaseCode<String, String>  {
    NONE("NONE", "不级联更新"),
    DIRECT_PARENT("DIRECT_PARENT", "一级父节点"),
    ALL_PARENTS("ALL_PARENTS", "全部父节点"),
    CASCADE_UPDATE_BY_CHILDREN("CASCADE_UPDATE_BY_CHILDREN", "根据子节点级联更新"),
    ALL_UPPER_NODES("ALL_UPPER_NODES", "上层所有节点"),
    DIRECT_CHILDREN("DIRECT_CHILDREN", "一级子节点"),
    ALL_CHILDREN("ALL_CHILDREN", "所有子节点"),
    PENDING_BROTHERS("PENDING_BROTHERS", "待处理的兄弟节点"),
    ;

    private final String code;

    private final String name;
}
