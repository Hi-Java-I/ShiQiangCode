package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 正序倒序
 * @author szz
 * @date 2023/4/25 17:23
 */
@AllArgsConstructor
@Getter
public enum SortEnum implements BaseCode<Integer, String> {

    DESC(1,"倒序"),
    ASC(2,"正序");

    private final Integer code;

    private final String name;
}
