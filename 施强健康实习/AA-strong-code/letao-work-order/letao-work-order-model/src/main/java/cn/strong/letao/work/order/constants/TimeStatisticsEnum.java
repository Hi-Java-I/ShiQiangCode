package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


@AllArgsConstructor
@Getter
@ConfigMappingName("时间统计范围")
public enum TimeStatisticsEnum implements BaseCode<Integer, String> {
    /**
     * 时间统计范围
     */
    TODAY(1, "今日"),
    THIS_WEEK(2, "本周"),
    THIS_MONTH(3, "本月"),
    YESTERDAY(4, "昨日"),
    LAST_WEEK(5, "上周"),
    LAST_MONTH(6,"上月")
    ;

    private final Integer code;
    private final String name;

}
