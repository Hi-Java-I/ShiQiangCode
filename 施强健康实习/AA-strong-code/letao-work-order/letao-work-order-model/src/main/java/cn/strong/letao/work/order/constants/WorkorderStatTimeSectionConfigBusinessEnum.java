package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 工单统计时间区间配置 业务id枚举
 * @author: dongzhengbei
 * @since: 2022.07.22 11:47
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("工单统计时间区间配置业务id枚举")
public enum WorkorderStatTimeSectionConfigBusinessEnum implements BaseCode<Integer, String> {
    HUIHUI_PRIVATECHAT(1, "茴茴私聊工单"),

    ;

    private final Integer code;
    private final String name;

}
