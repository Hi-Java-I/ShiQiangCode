package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 */
@Api("预约单变更枚举")
@Getter
public enum CureReserveChangeTypeEnum implements BaseCode<Integer, String> {
    /**
     * 变更类型 1:取消 2：核销
     */
    CANCEL(1,"取消"),
    WRITE_OFF(2,"核销");

    private final Integer code;
    private final String name;
    CureReserveChangeTypeEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
