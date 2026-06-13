package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 * 2023/3/23 16:06
 */
@Api("续方操作类型")
@Getter
public enum RenewalOperateTypeEnum implements BaseCode<Integer, String> {
    /**
     * 续方操作类型
     */
    CONTACT_DOCTOR(1,"1"),
    TWO(2,"2")
            ;
    private final Integer code;
    private final String name;
    RenewalOperateTypeEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
