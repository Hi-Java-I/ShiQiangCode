package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 * 2023/3/29 14:46
 */
@Api("是否沟通")
@Getter
public enum IsCommunicateEnum implements BaseCode<Integer, String> {
    /**
     * 是否沟通
     */
    NOT_COMMUNICATE(0,"否"),
    COMMUNICATE(1,"是");

    private final Integer code;
    private final String name;
    IsCommunicateEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
