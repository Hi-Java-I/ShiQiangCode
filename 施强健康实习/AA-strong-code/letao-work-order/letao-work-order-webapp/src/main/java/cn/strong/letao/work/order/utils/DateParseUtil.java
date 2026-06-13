package cn.strong.letao.work.order.utils;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.order.model.WorkorderInfo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static cn.strong.letao.work.order.constants.task.TaskConstants.MAX_LOCAL_DATE_TIME;
import static cn.strong.letao.work.order.constants.task.TaskConstants.MIN_LOCAL_DATE_TIME;

/**
 * 任务日期默认值转换工具类
 * @author szz
 * @date 2023/5/10 14:16
 */
public class DateParseUtil {
    private DateParseUtil() {}

    public static void processDefaultTimeToNull(List<WorkorderInfo> dataList) {
        if (CollectionUtils.isEmpty(dataList)) {
            return;
        }
        dataList.forEach(data -> {
            if (Objects.equals(data.getStartTime(), MIN_LOCAL_DATE_TIME)) {
                data.setStartTime(null);
            }
            if (Objects.equals(data.getTimeoutTime(), MAX_LOCAL_DATE_TIME)) {
                data.setTimeoutTime(null);
            }
            if (Objects.equals(data.getCompleteTime(), MIN_LOCAL_DATE_TIME)) {
                data.setCompleteTime(null);
            }
            if (Objects.nonNull(data.getPriority()) && data.getPriority() == 0) {
                data.setPriority(null);
            }
        });
    }

    public static void processDefaultTimeToNull(WorkorderInfo data) {
        if (Objects.isNull(data)) {
            return;
        }
        if (Objects.equals(data.getStartTime(), MIN_LOCAL_DATE_TIME)) {
            data.setStartTime(null);
        }
        if (Objects.equals(data.getTimeoutTime(), MAX_LOCAL_DATE_TIME)) {
            data.setTimeoutTime(null);
        }
        if (Objects.equals(data.getCompleteTime(), MIN_LOCAL_DATE_TIME)) {
            data.setCompleteTime(null);
        }
        if (Objects.nonNull(data.getPriority()) && data.getPriority() == 0) {
            data.setPriority(null);
        }
    }

    /**
     * 获取某天的零点零分
     * @param localDateTime
     * @return
     */
    public static Boolean equalsDayMinTime(LocalDateTime localDateTime) {
        int year = localDateTime.getYear();
        int month = localDateTime.getMonthValue();
        int dayOfMonth = localDateTime.getDayOfMonth();
        LocalDateTime dayMinTime = LocalDateTime.of(year, month, dayOfMonth, 0, 0);
        return Objects.equals(localDateTime, dayMinTime);
    }

    public static LocalDateTime getDayMinTime(LocalDateTime localDateTime) {
        int year = localDateTime.getYear();
        int month = localDateTime.getMonthValue();
        int dayOfMonth = localDateTime.getDayOfMonth();
        return LocalDateTime.of(year, month, dayOfMonth, 0, 0);
    }
}
