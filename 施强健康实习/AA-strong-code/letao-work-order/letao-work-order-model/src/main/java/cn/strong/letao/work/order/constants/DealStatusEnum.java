package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

@Api("处理状态")
@Getter
public enum DealStatusEnum implements BaseCode<Integer, String> {

    SUCCESS(1,"处理成功(工单待处理/处理中)"),
    FAIL(2,"处理失败(工单完成/工单失效)")
    ;

    private final Integer code;
    private final String name;

    DealStatusEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
