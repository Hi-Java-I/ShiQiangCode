package cn.strong.letao.work.order.constants.health;

import cn.strong.common.enums.BaseCode;
import io.swagger.annotations.Api;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 完成标签
 * 
 * @author Mars
 * @date 2023/11/1 10:27
 */
@AllArgsConstructor
@Getter
public enum StateTagEnum implements BaseCode<Integer, String> {
    /**
     * 完成标签
     */
    AUTO_COMPLETE(1,"自动完成（无痕迹）"),
    DA_COMPLETE(2,"健管完成"),
    AUTO_COMPLETE_WITH_TRACE(3,"自动完成（有痕迹）"),
    SYSTEM_COMPLETE(5,"系统完成"),
    INVALID_BEFORE(6,"已失效(处理前)"),
    INVALID_AFTER(7,"已失效(处理后)"),
    ;

    private final Integer code;
    private final String name;
}
