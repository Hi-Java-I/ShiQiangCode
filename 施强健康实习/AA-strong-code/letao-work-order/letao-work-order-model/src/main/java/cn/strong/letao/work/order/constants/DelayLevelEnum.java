package cn.strong.letao.work.order.constants;

import com.google.common.collect.ImmutableMap;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 延迟等级: messageDelayLevel=1s 5s 10s 30s 1m 2m 3m 4m 5m 6m 7m 8m 9m 10m 20m 30m 1h 2h
 *
 * @author jiayx
 * @email jiakme@163.com
 * @since 2023/1/6 上午10:00
 */
@Getter
@AllArgsConstructor
public enum DelayLevelEnum {

    /**
     * 秒-1
     */
    SECOND_1(1, "1s", TimeUnit.SECONDS.toMillis(1)),
    /**
     * 秒-5
     */
    SECOND_5(2, "5s", TimeUnit.SECONDS.toMillis(5)),
    /**
     * 秒-10
     */
    SECOND_10(3, "10s", TimeUnit.SECONDS.toMillis(10)),
    /**
     * 秒-30
     */
    SECOND_30(4, "30s", TimeUnit.SECONDS.toMillis(30)),
    /**
     * 分-1
     */
    MINUTE_1(5, "1m", TimeUnit.MINUTES.toMillis(1)),
    /**
     * 分-2
     */
    MINUTE_2(6, "2m", TimeUnit.MINUTES.toMillis(2)),
    /**
     * 分-3
     */
    MINUTE_3(7, "3m", TimeUnit.MINUTES.toMillis(3)),
    /**
     * 分-4
     */
    MINUTE_4(8, "4m", TimeUnit.MINUTES.toMillis(4)),
    /**
     * 分-5
     */
    MINUTE_5(9, "5m", TimeUnit.MINUTES.toMillis(5)),
    /**
     * 分-6
     */
    MINUTE_6(10, "6m", TimeUnit.MINUTES.toMillis(6)),
    /**
     * 分-7
     */
    MINUTE_7(11, "7m", TimeUnit.MINUTES.toMillis(7)),
    /**
     * 分-8
     */
    MINUTE_8(12, "8m", TimeUnit.MINUTES.toMillis(8)),
    /**
     * 分-9
     */
    MINUTE_9(13, "9m", TimeUnit.MINUTES.toMillis(9)),
    /**
     * 分-10
     */
    MINUTE_10(14, "10m", TimeUnit.MINUTES.toMillis(10)),
    /**
     * 分-30
     */
    MINUTE_30(15, "30m", TimeUnit.MINUTES.toMillis(30)),
    /**
     * 时-1
     */
    HOUR_1(16, "1h", TimeUnit.HOURS.toMillis(1)),
    /**
     * 时-2
     */
    HOUR_2(17, "2h", TimeUnit.HOURS.toMillis(2)),
    ;

    /**
     * 重试次数与延迟等级对应关系, 逐步提高延迟等级
     */
    private static final Map<Integer, DelayLevelEnum> DEFAULT_DELAY_NUM_LEVEL_MAP = ImmutableMap.<Integer, DelayLevelEnum>builder()
            .put(1, SECOND_30)
            .put(2, MINUTE_1)
            .put(3, MINUTE_5)
            .put(4, MINUTE_30)
            .put(5, HOUR_1)
            .build();

    private final int level;
    private final String name;
    private final long delayMills;

    /**
     * 根据重试次数, 返回延迟等级
     *
     * @param retryNum 重试次数
     */
    public static DelayLevelEnum getByRetryNum(Integer retryNum) {
        return DEFAULT_DELAY_NUM_LEVEL_MAP.getOrDefault(retryNum, HOUR_1);
    }
}