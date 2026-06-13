package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import lombok.Getter;

/**
 * 子状态
 * @author wangjie
 */
@Getter
public enum SecondStateEnum implements BaseCode<Integer,String> {

    /**
     * 子状态
     */
    RESOLVED(1,"已解决"),
    UNRESOLVED(2,"未解决"),
    NO_SOLVE(3,"无需解决"),
    CONDITION_INVALID(4,"条件失效"),
    OVERTIME_INVALID(5,"超时失效"),
    EXPIRED(6, "已过期"),
    ROLLBACK_AUTO_COMPLETE(7, "回滚自动完成"),
    ROLLBACK_AUTO_INVALID(8, "回滚自动失效"),
    ;

    private final Integer code;
    private final String name;

    SecondStateEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
