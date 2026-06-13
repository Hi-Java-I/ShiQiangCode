package cn.strong.letao.work.order.constants;

import cn.strong.common.enums.BaseCode;
import cn.strong.common.enums.ConfigMappingName;
import lombok.AllArgsConstructor;
import lombok.Getter;


/**
 * BD管理部门工单统计时间段
 *
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/13 10:54.
 */
@AllArgsConstructor
@Getter
@ConfigMappingName("BD管理部门工单统计时间段")
public enum BdManagerDeptWorkOrderStatTimeSection implements BaseCode<Integer, String> {
    TODAY(1, "今日"),
    THIS_WEEK(2, "本周"),
    THIS_MONTH(3, "本月");

    private final Integer code;
    private final String name;

}
