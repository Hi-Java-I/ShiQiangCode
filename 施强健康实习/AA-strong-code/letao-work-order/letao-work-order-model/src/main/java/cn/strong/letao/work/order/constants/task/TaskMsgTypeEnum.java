package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 消息事件枚举
 * @author szz
 * @date 2023/4/10 17:10
 */
@AllArgsConstructor
@Getter
public enum TaskMsgTypeEnum implements BaseCode<Integer, String> {
    DEAL(1,"执行"),
    TIMEOUT(2,"超时"),
    DENY(3,"拒绝");

    private final Integer code;

    private final String name;
}
