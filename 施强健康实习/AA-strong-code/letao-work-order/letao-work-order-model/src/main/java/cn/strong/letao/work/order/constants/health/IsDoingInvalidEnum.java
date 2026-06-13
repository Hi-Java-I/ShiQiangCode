package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

@Api("是否处理失效")
@Getter
public enum IsDoingInvalidEnum implements BaseCode<Integer, String> {
    NOT_DOING_INVALID(0,"否"),
    DOING_INVALID(1,"是");

    private final Integer code;
    private final String name;
    IsDoingInvalidEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
