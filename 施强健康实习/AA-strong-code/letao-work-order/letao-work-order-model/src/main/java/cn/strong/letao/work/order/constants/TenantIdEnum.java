package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 租户id
 */
@AllArgsConstructor
@Getter
public enum TenantIdEnum implements BaseCode<Integer,String> {
    STRONG_HEALTH(1,"施强健康"),
    STRONG_INNER(2,"施强内部员工");

    private Integer code;
    private String name;
}
