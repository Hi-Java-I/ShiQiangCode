package cn.strong.letao.work.task.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 日期工具类
 *
 * @author Mars
 * @date 2023/9/25 15:52
 */
public class Date2Util {
    private Date2Util() {}

    public static Set<LocalDate> getBetweenLocalDateList(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDate startDate = startTime.toLocalDate();
        LocalDate endDate = endTime.toLocalDate();

        long numOfDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

        return Stream.iterate(startDate, date -> date.plusDays(1))
                .limit(numOfDays)
                .collect(Collectors.toSet());
    }

}
