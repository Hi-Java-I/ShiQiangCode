package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import lombok.Getter;

/**
 * 挂起状态
 *
 * @author wangjie
 */
@Getter
public enum SuspendTagEnum implements BaseCode<Integer, String> {

    /**
     * 子状态
     */
    NOT_SUSPEND(0, "未挂起"),
    MANUAL_SUSPEND(1, "主动挂起"),
    AUTO_SUSPEND(2, "自动挂起"),
    ;

    private final Integer code;
    private final String name;

    SuspendTagEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }
}
