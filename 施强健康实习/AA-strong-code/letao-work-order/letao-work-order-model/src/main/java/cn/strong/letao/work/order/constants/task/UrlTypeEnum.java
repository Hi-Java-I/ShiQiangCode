package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 跳转类型枚举
 * @author szz
 * @date 2023/6/13 10:39
 */
@AllArgsConstructor
@Getter
public enum UrlTypeEnum implements BaseCode<Integer, String> {
    DEFAULT(0,"默认"),
    WEB(1,"Web"),
    H5(2,"H5"),
    PAD(3,"Pad"),
    APP(4,"App");

    private final Integer code;

    private final String name;
}
