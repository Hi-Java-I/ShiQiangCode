package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 任务事件枚举
 *
 * @author Mars
 * @date 2023/3/30 13:39
 */
@AllArgsConstructor
@Getter
public enum TaskEventEnum implements BaseCode<Integer, String>  {
    CREATE(1000, "创建任务"),
    UPDATE(1001, "修改任务"),
    CLAIM(1002, "认领任务"),
    DEAL(1003, "处理任务"),
    COMPLETE(1004, "完成任务"),
    DENY(1005, "拒绝任务"),
    REVOKE(1006, "撤回任务"),
    DELETE(1007, "删除任务"),
    TIMEOUT(1008, "超时任务"),
    ADD_PROCESS(1009, "添加任务处理过程"),
    INVALID(1010, "失效任务"),
    TRANSFER(1011, "转派任务"),

    ;

    private final Integer code;

    private final String name;
}
