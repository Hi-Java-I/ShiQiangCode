package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

@Api("处方状态变更枚举")
@Getter
public enum PrescriptionStatusChangeEnum implements BaseCode<Integer, String> {

    OTHER_STATUS(0,"未购,已全部购买,已下单,部分购买,已取消"),
    INVALID_STATUS(1,"已作废,已失效")
    ;

    private final Integer code;
    private final String name;

    PrescriptionStatusChangeEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
