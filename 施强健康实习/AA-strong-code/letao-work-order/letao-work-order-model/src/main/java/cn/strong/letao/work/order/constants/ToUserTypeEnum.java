package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
@ConfigMappingName("消息发送给用户的用户类型")
public enum ToUserTypeEnum implements BaseCode<Integer, String> {
    CREATED_BY(1, "创建人"),
    BELONG_USER(2, "接收人");

    private final Integer code;
    private final String name;

}
