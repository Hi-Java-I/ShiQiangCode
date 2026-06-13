package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

@Api("转交状态")
@Getter
public enum TransferStatusEnum implements BaseCode<Integer, String> {
    SUCCESS(0,"成功"),
    EXIST_DOING_INVALID(1,"存在处理中工单失效")
    ;
    private final Integer code;
    private final String name;
    TransferStatusEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
