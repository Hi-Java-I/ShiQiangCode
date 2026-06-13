package cn.strong.letao.work.order.constants.task;

import cn.strong.common.enums.BaseCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 重复事件频率枚举
 *
 * @author Mars
 * @date 2023/9/17 16:53
 */
@AllArgsConstructor
@Getter
public enum RepeatEventFreqEnum implements BaseCode<String, String> {
    DAILY("DAILY", "每天"),
    WEEKLY("WEEKLY", "每周"),
    MONTHLY("MONTHLY", "每月"),
    YEARLY("YEARLY", "每年");

    private final String code;

    private final String name;
}
