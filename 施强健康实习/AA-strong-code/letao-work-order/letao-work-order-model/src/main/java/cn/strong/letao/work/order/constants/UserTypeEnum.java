package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
@ConfigMappingName("用户类型")
public enum UserTypeEnum implements BaseCode<Integer, String> {
    SELF(1, "个人"),
    DEPT(2, "本部门"),
    CHILDREN_DEPT(3, "子级部门"),
    SELF_AND_CHILDREN_DEPT(23, "自己及子级部门");

    private final Integer code;
    private final String name;

}
