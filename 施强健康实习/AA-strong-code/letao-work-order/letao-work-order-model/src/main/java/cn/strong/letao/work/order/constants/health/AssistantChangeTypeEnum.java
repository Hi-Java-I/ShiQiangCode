package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.Getter;

/**
 * @author wangjie
 * 2023/7/12 11:28
 */
@Api("是否沟通")
@Getter
public enum AssistantChangeTypeEnum implements BaseCode<Integer, String> {
    /**
     * 变更类型 1:坐班中-->休息中  2:休息中-->坐班中
     */
    AT_REST(1,"坐班中-->休息中"),
    ON_DUTY(2,"休息中-->坐班中");

    private final Integer code;
    private final String name;
    AssistantChangeTypeEnum(int code, String name) {
        this.code=code;
        this.name=name;
    }
}
