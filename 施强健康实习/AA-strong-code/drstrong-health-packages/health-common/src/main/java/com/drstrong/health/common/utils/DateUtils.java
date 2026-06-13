package com.drstrong.health.common.utils;

import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.time.temporal.WeekFields;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 日期工具类
 * @author: Mars
 * @date: 2021/9/8 16:34
 */
public abstract class DateUtils {

	public static final String SEASON_FALG = "Q";// 分割季度标识2017Q4

    public static final String YYYY = "yyyy";
    public static final String MMDD = "MMdd";
    public static final String YYYYMM = "yyyyMM";
    public static final String YYYY_MM = "yyyy-MM";
    public static final String YYYYMMDD = "yyyyMMdd";
    public static final String YYYY_MM_DD = "yyyy-MM-dd";
    public static String YY_MM_DD = "yyyy-MM-dd";
    public static final String YYYY_MM_DD_CHINESE = "yyyy年MM月dd日";

    public static final String YYMMDD_HHMM = "yyyyMMdd-HH:mm";
    public static final String YYMMDD_HH_MM_SS = "yyyyMMdd HH:mm:ss";
    public static final String YYMMDD_HHMMSS = "yyyy/MM/dd HH:mm:ss";
    public static final String YY_MM_DD_HH_MM = "yyyy-MM-dd:HH:mm";
    public static final String YY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";
    public static final String YY_MM_DD_HH_MM_SS_SSS = "yyyy-MM-dd HH:mm:ss:SSS";

	// 季末日期
	public static List<String> SEASON_END_DATE_STRING = Arrays.asList(new String[] { "0331", "0630", "0930", "1231" });


    /**
     * 清空 时分秒
     *
     * @param date
     *            2019-12-04 13:55:1
     * @return 2019-12-04 0:0:0
     */
    public static LocalDateTime trimHms(LocalDateTime date) {
        return LocalDateTime.of(date.toLocalDate(), LocalTime.of(0, 0, 0));
    }

    /**
     * Date --> LocalDate
     * @param date
     * @return
     */
    public static LocalDate dateToLocalDate(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        LocalDateTime localDateTime = LocalDateTime.ofInstant(instant, zone);
        return localDateTime.toLocalDate();
    }

    /**
     * Date --> LocalDateTime
     * @param date
     * @return
     */
    public static LocalDateTime dateToLocalDateTime(Date date) {
        Instant instant = date.toInstant();
        ZoneId zone = ZoneId.systemDefault();
        return LocalDateTime.ofInstant(instant, zone);
    }

    /**
     * LocalDateTime --> Date
     * @param localDateTime
     * @return
     */
    public static Date localDateTimeToDate(LocalDateTime localDateTime) {
        ZoneId zoneId = ZoneId.systemDefault();
        ZonedDateTime zdt = localDateTime.atZone(zoneId);
        return Date.from(zdt.toInstant());
    }

    /**
     * 获取今日开始时间 2019-12-04 13:55:1
     *
     * @return 2019-12-04 0:0:0
     */
    public static LocalDateTime trimNowHms() {
        return trimHms(LocalDateTime.now());
    }

    public static int getYear(LocalDateTime date) {
		return date.getYear();
	}

	public static int getMonth(LocalDateTime date) {
		return date.getMonthValue();
	}

	public static String getYearAndWeek(LocalDateTime localDate) {
        WeekFields weekFields = WeekFields.of(DayOfWeek.MONDAY,1);
        int year = localDate.get(weekFields.weekBasedYear());
        int week = localDate.get(weekFields.weekOfWeekBasedYear());
		return year + "" + week;
	}

	public static String getYearAndMonth(LocalDateTime localDate) {
		int year = localDate.getYear();
		int month = localDate.getMonthValue();
		return year + "" + month;
	}

	/**
	 * 获取两个时间中较晚的
	 *
	 * @param localDate1
	 * @param localDate2
	 * @return
	 */
	public static LocalDateTime getAfterDate(LocalDateTime localDate1, LocalDateTime localDate2) {
		if (localDate1 == null && localDate2 == null) {
			return null;
		} else if (localDate1 != null && localDate2 == null) {
			return localDate1;
		} else if (localDate1 == null && localDate2 != null) {
			return localDate2;
		} else {
			return localDate1.isAfter(localDate2) ? localDate1 : localDate2;
		}
	}

	/**
	 * 获取两个时间中较早的
	 *
	 * @param localDate1
	 * @param localDate2
	 * @return
	 */
	public static LocalDateTime getBeforeDate(LocalDateTime localDate1, LocalDateTime localDate2) {
		if (localDate1 == null && localDate2 == null) {
			return null;
		} else if (localDate1 != null && localDate2 == null) {
			return localDate1;
		} else if (localDate1 == null && localDate2 != null) {
			return localDate2;
		} else {
			return localDate1.isBefore(localDate2) ? localDate1 : localDate2;
		}
	}

	/**
	 * 获取某天的下day天的日期，如输入date：20151201 12:09:23 day:2 返回20151203 00:00:00
	 *
	 * @param localDate
	 * @param day
	 * @return
	 */
	public static LocalDateTime getTrimAfterDays(LocalDateTime localDate, int day) {
		return trimHms(localDate.plusDays(day));
	}

	/**
	 * 获得某天的上一天最早日期。如输入20151203 12:09:23 返回：20151202 00:00:00
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getTrimLastDate(LocalDateTime localDate) {
		return getTrimAfterDays(localDate, -1);
	}

    /**
     * 获得某天的下一天最早日期。如输入20151203 12:09:23 返回：20151204 00:00:00
     *
     * @param localDate
     * @return
     */
    public static LocalDateTime getTrimNextDate(LocalDateTime localDate) {
        return getTrimAfterDays(localDate, 1);
    }

    /**
     * 获取某天的下day天的日期，如输入date：20151201 12:09:23 day:2 返回20151203 12:09:23
     *
     * @param date
     * @param day
     * @return
     */
    public static LocalDateTime getAfterDays(LocalDateTime date, int day) {
        return date.plusDays(day);
    }

    /**
	 * 获得某天的最早日期和下一天最早日期。如输入20151203 12:09:23 返回：20151203 00:00:00,20151204 00:00:00
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime[] getTrimAndTrimeNextDate(LocalDateTime localDate) {
		LocalDateTime[] dates = new LocalDateTime[2];
		dates[0] = trimHms(localDate);
		dates[1] = getTrimNextDate(localDate);
		return dates;
	}

	public static boolean isSameYear(LocalDateTime localDate1, LocalDateTime localDate2) {
		int year1 = localDate1.getYear();
		int year2 = localDate2.getYear();
		return year1 == year2;
	}

	public static boolean isSameYearAndSeason(LocalDateTime localDate1, LocalDateTime localDate2) {

		int year1 = localDate1.getYear();
		int season1 = getSeasonIndex(localDate1);
		int year2 = localDate2.getYear();
		int season2 = getSeasonIndex(localDate2);
		return year1 == year2 && season1 == season2;
	}

	public static boolean isSameDate(LocalDateTime localDate1, LocalDateTime localDate2) {
		int year1 = localDate1.getYear();
		int day1 = localDate1.getDayOfYear();
		int year2 = localDate2.getYear();
		int day2 = localDate2.getDayOfYear();
		return year1 == year2 && day1 == day2;
	}

	public static boolean isSameWeek(LocalDateTime localDate1, LocalDateTime localDate2) {
        WeekFields weekFields = WeekFields.of(DayOfWeek.MONDAY,1);

        int year1 = localDate1.get(weekFields.weekBasedYear());
        int week1 = localDate1.get(weekFields.weekOfWeekBasedYear());

        int year2 = localDate2.get(weekFields.weekBasedYear());
        int week2 = localDate2.get(weekFields.weekOfWeekBasedYear());

		return year1 == year2 && week1 == week2;
	}

	public static boolean isSameMonth(LocalDateTime localDate1, LocalDateTime localDate2) {
		int year1 = localDate1.getYear();
		int month1 = localDate1.getMonthValue();
		int year2 = localDate2.getYear();
		int month2 = localDate2.getMonthValue();
		return year1 == year2 && month1 == month2;
	}

	public static int getSeasonIndex(LocalDateTime date) {
		return (date.getMonthValue() - 1) / 3 + 1;
	}

	public static String getYearAndSeason(LocalDateTime localDate) {
		return getYearAndSeason(localDate, SEASON_FALG);
	}

	/**
	 * 获取指定日期的年份+月份
	 *
	 * @param localDate
	 * @param flag
	 *            返回格式: flag="Q": 2017Q3; 其他: 2017年3季度
	 * @return
	 */
	public static String getYearAndSeason(LocalDateTime localDate, String flag) {
		int year = localDate.getYear();
		int season = getSeasonIndex(localDate);
		if (SEASON_FALG.equalsIgnoreCase(flag)) {
			return year + SEASON_FALG + season;
		}
		return year + "年" + season + "季度";
	}

	/**
	 * 获取季度名称
	 *
	 * @return
	 */
	public static List<String> getSeasonTitleOfLastTwoYears(LocalDateTime localDate) {
		List<String> seasonTitle = new ArrayList<>();
		seasonTitle.add(getSeasonOfLastTwoYears(localDate));
		for (int i = 0; i < 8; i++) {
			seasonTitle.add(getNextSeason(seasonTitle.get(i)));
		}
		return seasonTitle;
	}

	/**
	 * 获取下一个季节字符串 格式: yyyy+"Q"+season
	 *
	 * @param seasonStr
	 * @return
	 */
	public static String getNextSeason(String seasonStr) {
		return getNextSeason(seasonStr, SEASON_FALG);
	}

	/**
	 * 获取下一个季节字符串 格式: 根据flag确定
	 *
	 * @param seasonStr
	 * @param flag
	 * @return
	 */
	public static String getNextSeason(String seasonStr, String flag) {
		int year = Integer.parseInt(seasonStr.substring(0, 4));
		int season = Integer.parseInt(seasonStr.substring(5, 6));
		if (season == 4) {
			year++;
			season = 1;
		} else {
			season++;
		}
		if (SEASON_FALG.equalsIgnoreCase(flag)) {
			return year + SEASON_FALG + season;
		}
		return year + "年" + season + "季度";
	}

	/**
	 * 获取两年前的季度
	 *
	 * @param localDate
	 * @return
	 */
	public static String getSeasonOfLastTwoYears(LocalDateTime localDate) {
		LocalDateTime oldLocalDateTime = localDate.minusYears(2);
		return getYearAndSeason(oldLocalDateTime, SEASON_FALG);
	}

	/**
	 * 获取所有的季度名称
	 *
	 * @return
	 */
	public static List<String> getAllSeasonTitle() {
		List<String> seasonTitle = new ArrayList<>();
		LocalDateTime oldLocalDateTime = LocalDateTime.of(1990, 10, 01, 0, 0, 0);
		// 取一个尽可能早的季度, 作为第一个季度
		String season = getYearAndSeason(oldLocalDateTime, SEASON_FALG);
		seasonTitle.add(season);
		// 当季为最后一个季度
		String currSeason = getYearAndSeason(LocalDateTime.now(), SEASON_FALG);
		while (season.compareTo(currSeason) < 0) {
			season = getNextSeason(CollectionUtils.lastElement(seasonTitle));
			seasonTitle.add(season);
		}
		return seasonTitle;
	}

	/**
	 * 获取上一个季节字符串 格式: yyyy+"Q"+season
	 * <p>
	 * 格式: yyyy+"Q"+season
	 *
	 * @param seasonStr
	 * @return
	 */
	public static String getPreviousSeason(String seasonStr) {
		int year = Integer.parseInt(seasonStr.substring(0, 4));
		int season = Integer.parseInt(seasonStr.substring(5, 6));
		if (season == 1) {
			year--;
			season = 4;
		} else {
			season--;
		}
		return String.format("%s%s%s", year, SEASON_FALG, season);
	}

	/**
	 * 计算某季度期初日期，比如2015年第一季度是2014-12-31，2015年第二季度是2015-03-31
	 *
	 * @param seasonStr
	 *            2015Q1
	 * @return
	 */
	public static LocalDateTime getBaseDateOfSeason(String seasonStr) {
		int year = Integer.parseInt(seasonStr.substring(0, 4));
		int season = Integer.parseInt(seasonStr.substring(5, 6));

		String monthDay = "";
		switch (season) {
		case 2:
			monthDay = SEASON_END_DATE_STRING.get(0);
			break;
		case 3:
			monthDay = SEASON_END_DATE_STRING.get(1);
			break;
		case 4:
			monthDay = SEASON_END_DATE_STRING.get(2);
			break;
		case 1:
			year = year - 1;
			monthDay = SEASON_END_DATE_STRING.get(3);
			break;
		}
		int month = Integer.parseInt(monthDay.substring(0, 2));
		int day = Integer.parseInt(monthDay.substring(2, 4));
		return LocalDateTime.of(year, month, day, 0, 0, 0);
	}

	/**
	 * 计算某季度期末日期,比如2015年第一季度是2015-03-31,2015年第二季度是2015-06-30
	 *
	 * @param seasonStr
	 * @return
	 */
	public static LocalDateTime getEndDateOfSeason(String seasonStr) {
		int year = Integer.parseInt(seasonStr.substring(0, 4));
		int season = Integer.parseInt(seasonStr.substring(5, 6));

		String monthDay = "";
		switch (season) {
		case 1:
			monthDay = SEASON_END_DATE_STRING.get(0);
			break;
		case 2:
			monthDay = SEASON_END_DATE_STRING.get(1);
			break;
		case 3:
			monthDay = SEASON_END_DATE_STRING.get(2);
			break;
		case 4:
			monthDay = SEASON_END_DATE_STRING.get(3);
			break;
		}
		int month = Integer.parseInt(monthDay.substring(0, 2));
		int day = Integer.parseInt(monthDay.substring(2, 4));
		return LocalDateTime.of(year, month, day, 0, 0, 0);
	}

	/**
	 * 计算某季度第一天,比如2015年第一季度是2015-01-01,2015年第二季度是2015-04-01
	 *
	 * @param seasonStr
	 * @return
	 */
	public static LocalDateTime getFirstDateOfSeason(String seasonStr) {
		int year = Integer.parseInt(seasonStr.substring(0, 4));
		int season = Integer.parseInt(seasonStr.substring(5, 6));
		int month = 1;
		int day = 1;
		switch (season) {
		case 1:
			month = 1;
			break;
		case 2:
			month = 4;
			break;
		case 3:
			month = 7;
			break;
		case 4:
			month = 10;
			break;
		}
		return LocalDateTime.of(year, month, day, 0, 0, 0);
	}

	/**
	 * 获取某季度的季度初和季度末日期
	 *
	 * @param seasonStr
	 * @return
	 */
	public static Map<String, LocalDateTime> getFirstAndEndDateOfSeason(String seasonStr) {
		Map<String, LocalDateTime> map = new HashMap<>();
		LocalDateTime firstDateOfSeason = getFirstDateOfSeason(seasonStr);
		LocalDateTime endDateOfSeason = getEndDateOfSeason(seasonStr);
		map.put("first", firstDateOfSeason);
		map.put("end", endDateOfSeason);
		return map;
	}

	/**
	 * 获取一个区间之内的季度
	 *
	 * @param from
	 * @param to
	 *            不包含to的季度
	 * @param flag
	 *            为Q时季度格式为yyyyQs
	 * @return
	 */
	public static List<String> getSeasonByDuration(LocalDateTime from, LocalDateTime to, String flag) {
		List<String> seasonTitle = new ArrayList<>();
		String fromSeason = getYearAndSeason(from, flag);
		String toSeason = getYearAndSeason(to, flag);
		String nextSeason = fromSeason;
		seasonTitle.add(fromSeason);
		if (fromSeason.equals(toSeason)) {
			return seasonTitle;
		}
		while (true) {
			nextSeason = getNextSeason(nextSeason, flag);
			if (nextSeason.equals(toSeason)) {
				break;
			}
			seasonTitle.add(nextSeason);
		}
		return seasonTitle;
	}

	/**
	 * 获取一个区间之内的季度 包含 from - to的季度
	 *
	 * @param from
	 * @param to
	 * @param flag
	 *            为Q时季度格式为yyyyQs
	 * @return
	 */
	public static List<String> getSeasonsByDuration(LocalDateTime from, LocalDateTime to, String flag) {
		List<String> seasonTitle = new ArrayList<>();
		String fromSeason = getYearAndSeason(from, flag);
		String toSeason = getYearAndSeason(to, flag);
		String nextSeason = fromSeason;
		seasonTitle.add(fromSeason);
		if (fromSeason.equals(toSeason)) {
			return seasonTitle;
		}
		while (true) {
			nextSeason = getNextSeason(nextSeason, flag);
			if (nextSeason.equals(toSeason)) {
				seasonTitle.add(nextSeason);
				break;
			}
			seasonTitle.add(nextSeason);
		}
		return seasonTitle;
	}

	public static LocalDateTime getFirstDateOfSeason(LocalDateTime date) {
		String seasonStr = getYearAndSeason(date);
		return getFirstDateOfSeason(seasonStr);
	}

	public static LocalDateTime getEndDateOfSeason(LocalDateTime date) {
		String seasonStr = getYearAndSeason(date);
		return getEndDateOfSeason(seasonStr);
	}

	// endregion Season
	// region getBase

	/**
	 * 获取上个月的最后一天
	 *
	 * @param month
	 * @return
	 */
	public static LocalDateTime getBaseDateOfMonth(String month) {
		SimpleDateFormat sdf = new SimpleDateFormat(YYYYMM);
		Date baseDate;
		try {
			baseDate = sdf.parse(month);
		} catch (ParseException e) {
			throw new RuntimeException(); // 不会发生的
		}
		Instant instant = baseDate.toInstant();
		ZoneId zoneId = ZoneId.systemDefault();
		LocalDateTime localDate = instant.atZone(zoneId).toLocalDateTime();
		return localDate.minusMonths(1).with(TemporalAdjusters.lastDayOfMonth());
	}

    public static LocalDateTime getFirstDateOfYear(LocalDateTime localDate) {
        return LocalDateTime.of(localDate.getYear(), 1, 1, 0, 0, 0);
    }

    /**
     * 获取指定日期当前年份的最后一天
     *
     * @param localDate
     * @return
     */
    public static LocalDateTime getLastDayOfYear(LocalDateTime localDate) {
        return LocalDateTime.of(localDate.getYear(), 12, 31, 0, 0, 0);
    }


    /**
	 * 计算某年代期初日期，比如2015年期初是2014-12-31，2013年期初是2012-12-31
	 *
	 * @param year
	 * @return
	 */
	public static LocalDateTime getBaseDateOfYear(int year) {
		return LocalDateTime.of(year - 1, 12, 31, 0, 0, 0);
	}

	/**
	 * 倒推month个月的日期
	 *
	 * @param month
	 * @return
	 */
	public static LocalDateTime getBaseDateOfLastMonth(int month) {
		return getBaseDateOfLastMonth(month, LocalDateTime.now());
	}

	/**
	 * 倒推month个月的日期
	 *
	 * @param month
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getBaseDateOfLastMonth(int month, LocalDateTime localDate) {
		return localDate.minusMonths(month);
	}

	/**
	 * 前推week个周的日期
	 *
	 * @param week
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getBaseDateOfPreviousWeek(int week, LocalDateTime localDate) {
		return localDate.plusWeeks(week);
	}

	/**
	 * 倒推week周的日期
	 *
	 * @param week
	 * @return
	 */
	public static LocalDateTime getBaseDateOfLastWeek(int week) {
		return getBaseDateOfLastWeek(week, LocalDateTime.now());
	}

	public static LocalDateTime getBaseDateOfLastWeek(int week, LocalDateTime localDate) {
		return localDate.minusWeeks(week);

	}

	// endregion getBaseDate
	// region dateToStr

	/**
	 * 日期转换成字符串
	 *
	 * @param localDate
	 * @return str yyyy-MM-dd格式
	 */
	public static String dateToStr(LocalDateTime localDate) {
		return dateToStr(localDate, YYYYMMDD);
	}

	/**
	 * 日期转换成字符串
	 *
	 * @param localDate
	 * @param dateFormat
	 * @return
	 */
	public static String dateToStr(LocalDateTime localDate, String dateFormat) {
		if (localDate == null) {
			return null;
		}
		return localDate.format(DateTimeFormatter.ofPattern(dateFormat));
	}

	/**
	 * 字符串转换成日期，yyyy-MM-dd HH:mm:ss
	 *
	 * @param str
	 * @return endDate
	 */
	public static LocalDateTime strToDate(String str) {
		return strToDate(str, YY_MM_DD_HH_MM_SS);
	}

	/**
	 * 字符串转换成日期
	 *
	 * @param str
	 * @return endDate
	 */
	public static LocalDateTime strToDate(String str, String dateFormat) {
		if (StringUtils.isEmpty(str)) {
			return null;
		}
		SimpleDateFormat format = new SimpleDateFormat(dateFormat);
		Date date = null;
		try {
			date = format.parse(str);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		Instant instant = date.toInstant();
		ZoneId zoneId = ZoneId.systemDefault();
		return instant.atZone(zoneId).toLocalDateTime();
	}

	// endregion dateToStr
	// region is

	public static boolean isYesterday(LocalDateTime localDateTime) {

		Duration duration = Duration.between(localDateTime, LocalDateTime.now());

		long oneDay = 24 * 60 * 60 * 1000L;
		// 两个时间的毫秒差
		long delta = duration.toMillis();
		return delta >= 0 && delta < oneDay;
	}

	/**
	 * 判断是否为当年
	 *
	 * @param date
	 * @return
	 */
	public static boolean isThisYear(LocalDateTime date) {
		int lastValueYear = date.getYear();
		int nowYear = LocalDateTime.now().getYear();
		return lastValueYear == nowYear;
	}

	/**
	 * 判断日期是否为当月最后一周的周n
	 *
	 * @param localDate
	 * @param weekDay
	 * @return
	 */
	public static boolean isLastWeekDay(LocalDateTime localDate, int weekDay) {
		// 1. 判断是不是周n
		int dayOfWeek = localDate.getDayOfWeek().getValue();
		if (dayOfWeek != weekDay) {
			return false;
		}

		// 2. 判断日期距离月最后一天是否大于6， 大于说明不是最后一周，小于，说明是最后一周
		// 2.1 拿到当前天数
		int dayOfMonth = localDate.getDayOfMonth();
		// 2.2 拿到本月总天数本月的最后一天
		int actualMaximum = (localDate.with(TemporalAdjusters.lastDayOfMonth()).getDayOfMonth());
		if (actualMaximum - dayOfMonth > 6) {
			return false;
		}
		return true;
	}

	/**
	 * 是否是周n
	 *
	 * @param localDate
	 * @param weekDay
	 * @return
	 */
	public static boolean isWeekDay(LocalDateTime localDate, int weekDay) {
		// 判断是不是周n
		int dayOfWeek = localDate.getDayOfWeek().getValue();

		return dayOfWeek == weekDay;
	}

	public static boolean isEndDateOfSeason(LocalDateTime date) {
		String day = dateToStr(date, MMDD);
		return SEASON_END_DATE_STRING.contains(day);
	}

	// endregion is
	// region list

	/**
	 * 从from日期到to日期（不包含），获得期间内的每日日期列表
	 *
	 * @param from
	 * @param to
	 * @return
	 */
	public static List<LocalDateTime> getDailyDateList(LocalDateTime from, LocalDateTime to) {
		return getPeriodicDateList(from, to, ChronoUnit.DAYS, 1);
	}

	/**
	 * 从from日期到to日期（不包含），获得期间内的每周日期列表
	 *
	 * @param from
	 * @param to
	 * @return
	 */
	public static List<LocalDateTime> getWeeklyDateList(LocalDateTime from, LocalDateTime to) {
		return getPeriodicDateList(from, to, ChronoUnit.DAYS, 7);
	}

	/**
	 * 从from日期到to日期（不包含），获得期间内的每(指定日期步长)日期列表
	 *
	 * @param from
	 * @param to
	 * @param frequency
	 *            跳跃频率，使用Calendar枚举
	 * @param step
	 *            跳跃日期步长
	 * @return
	 */
	public static List<LocalDateTime> getPeriodicDateList(LocalDateTime from, LocalDateTime to, ChronoUnit frequency,
			int step) {

		long toTime = to.toInstant(ZoneOffset.of("+8")).toEpochMilli();

		List<LocalDateTime> list = new ArrayList<>();
		while (from.toInstant(ZoneOffset.of("+8")).toEpochMilli() < toTime) {
			list.add(from);

			from = from.plus(step, frequency);
		}

		return list;
	}

	public static LocalDateTime getStartTimeOfToday() {
		return trimHms(LocalDateTime.now());
	}

	/**
	 * 获取两个日期之间每个月月初的日期list
	 */
	public static List<LocalDateTime> getMonthlyDateList(LocalDateTime startDate, LocalDateTime endDate) {
		List<LocalDateTime> dates = new ArrayList<>();
		startDate = startDate.with(TemporalAdjusters.lastDayOfMonth()).plusDays(1);
		while (!startDate.isAfter(endDate)) {
			dates.add(startDate);
			startDate = startDate.plusMonths(1);
		}

		return dates;
	}

	/**
	 * 将源date（<code>sourceDateList</code>）和比对date（<code>accordingDateList</code>
	 * ）日期比对，找到最佳源date的索引映射关系。
	 *
	 * @param sourceDateList
	 * @param accordingDateList
	 * @return
	 */
	public static List<Integer> getAccordingIndex(List<LocalDateTime> sourceDateList,
			List<LocalDateTime> accordingDateList) {
		List<Integer> accordingIndexs = new ArrayList<>(accordingDateList.size());
		Integer index = 0;
		for (LocalDateTime accordingDate : accordingDateList) {
			if (index == null) {
				index = 0;
			}
			index = caculateIndex(index, accordingDate, sourceDateList);
			accordingIndexs.add(index);
		}
		return accordingIndexs;
	}

	/**
	 * 根据输入数据序列，在指定日期序列上面找到相关值。
	 * <p>
	 * 举例：输入基金净值序列，找到该基金在周频日期(<code>accordingDateList</code>)的累计净值序列。
	 *
	 * @param sourceList
	 *            至少有一条记录，否则程序会报错
	 * @param sourceDateExtractor
	 * @param accordingDateList
	 * @param resultAdapter
	 * @return
	 */
	public static <T, R> List<R> acccording(List<T> sourceList, Function<T, LocalDateTime> sourceDateExtractor,
			List<LocalDateTime> accordingDateList, Function<T, R> resultAdapter) {
		List<LocalDateTime> sourceDateList = sourceList.stream().map(j -> sourceDateExtractor.apply(j))
				.collect(Collectors.toList());

		List<Integer> accordingIndexList = getAccordingIndex(sourceDateList, accordingDateList);
		return accordingIndexList.stream().map(idx -> {
			R r = null;
			if (idx == null) {
				return r;
			} else {
				T source = sourceList.get(idx);
				r = resultAdapter.apply(source);
			}
			return r;
		}).collect(Collectors.toList());
	}

	public static List<LocalDateTime> getLowestFrequencyDates(List<List<LocalDateTime>> dateListList) {
		if (dateListList == null || dateListList.isEmpty()) {
			return new ArrayList<>();
		}
		for (List<LocalDateTime> dateList : dateListList) {
			if (dateList.isEmpty()) {
				return new ArrayList<>();
			}
		}
		if (dateListList.size() == 1) {
			return dateListList.get(0);
		}
		LocalDateTime start = dateListList.stream().max((d1, d2) -> d1.get(0).compareTo(d2.get(0))).get().get(0);
		List<LocalDateTime> earliestOverOne = dateListList.stream()
				.min((d1, d2) -> d1.get(d1.size() - 1).compareTo(d2.get(d2.size() - 1))).get();
		LocalDateTime end = earliestOverOne.get(earliestOverOne.size() - 1);
		List<List<LocalDateTime>> cuttedDateListList = new ArrayList<>();
		for (List<LocalDateTime> list : dateListList) {
			List<LocalDateTime> cuttedlist = list.stream().filter(date -> !date.isBefore(start))
					.filter(date -> !date.isAfter(end)).collect(Collectors.toList());
			cuttedDateListList.add(cuttedlist);
		}

		List<LocalDateTime> shortestDateList = null;
		for (List<LocalDateTime> list : cuttedDateListList) {
			if (shortestDateList == null) {
				shortestDateList = list;
			}
			if (list.size() < shortestDateList.size()) {
				shortestDateList = list;
			}
		}

		return shortestDateList;
	}

	/**
	 * 获取一组数据中时间频率最低的list
	 *
	 * @param sourceDataListList
	 * @param sourceDateExtractor
	 * @return
	 */
	public static <T> List<LocalDateTime> getLowestFrequencyDates(List<List<T>> sourceDataListList,
			Function<T, LocalDateTime> sourceDateExtractor) {
		List<List<LocalDateTime>> dateListList = new ArrayList<>();
		sourceDataListList.forEach(sourceDateList -> {
			List<LocalDateTime> dateList = sourceDateList.stream()
					.map(sourseData -> sourceDateExtractor.apply(sourseData)).collect(Collectors.toList());
			dateListList.add(dateList);
		});

		return getLowestFrequencyDates(dateListList);
	}

	public static LocalDateTime getFirstMonthEndDateOfSeason(LocalDateTime localDate) {
		int year = localDate.getYear();
		int season = getSeasonIndex(localDate);
		if (season == 1) {
			return LocalDateTime.of(year, 1, 31, 0, 0, 0);
		} else if (season == 2) {
			return LocalDateTime.of(year, 4, 30, 0, 0, 0);
		} else if (season == 3) {
			return LocalDateTime.of(year, 7, 31, 0, 0, 0);
		} else if (season == 4) {
			return LocalDateTime.of(year, 10, 31, 0, 0, 0);
		}
		return LocalDateTime.now();
	}

	/**
	 * 获取某个日期所在月份的第一天
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getFirstDateOfMonth(LocalDateTime localDate) {
		return localDate.with(TemporalAdjusters.firstDayOfMonth());
	}

	/**
	 * 获取某月的月初和月末日期
	 *
	 * @param monthStr
	 * @return
	 */
	public static Map<String, LocalDateTime> getFirstAndEndDateOfMonth(String monthStr) {
		Map<String, LocalDateTime> map = new HashMap<>();
		SimpleDateFormat dateFormat = new SimpleDateFormat(YYYY_MM_DD);
		String beginStr = monthStr + "-01";
		try {
			Date baseDate = dateFormat.parse(beginStr);
			Instant instant = baseDate.toInstant();
			ZoneId zoneId = ZoneId.systemDefault();
			LocalDateTime beginTo = instant.atZone(zoneId).toLocalDateTime();
			LocalDateTime endTo = beginTo.with(TemporalAdjusters.lastDayOfMonth());
			map.put("first", beginTo);
			map.put("end", endTo);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return map;
	}

	public static LocalDateTime getLastDateByStep(LocalDateTime localDate, int step) {
		return getTrimAfterDays(localDate, -step);
	}

	public static LocalDateTime getLastFriday(LocalDateTime localDate) {
		return localDate.plusDays(1).minusWeeks(1).with(DayOfWeek.FRIDAY);
	}

	/**
	 * 获取指定日期最近一个季度的期末日期
	 *
	 * @param date
	 * @return
	 */
	public static LocalDateTime getLastEndDateOfSeason(LocalDateTime date) {
		String seasonStr = getYearAndSeason(date);
		return getBaseDateOfSeason(seasonStr);
	}

	/**
	 * 取得基准日期当月最后一个星期n的日期
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getLastWeekDayOfBaseMonth(LocalDateTime localDate, int weekDay) {

		LocalDateTime beforeDate = localDate.with(TemporalAdjusters.lastDayOfMonth());
		int difference = weekDay - beforeDate.getDayOfWeek().getValue();
		if (difference > 0) {
			// 根据月末最后一天是星期几，向前偏移至最近的周日
			return beforeDate.plusDays(difference - 7);
		} else if (difference == 0) {
		} else if (difference < 0) {
			// 根据月末最后一天是星期几，向前偏移至最近的周日
			return beforeDate.plusDays(difference);
		}
		return beforeDate;
	}

	/**
	 * 获取某个日期所在月份的最后一天
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getLastDateOfMonth(LocalDateTime localDate) {
		return localDate.with(TemporalAdjusters.lastDayOfMonth());
	}

	/**
	 * 获取最近半年的日期（二季度末或四季度末）
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getLastEndDateOfHalfYear(LocalDateTime localDate) {
		LocalDateTime lastSeason = getLastEndDateOfSeason(localDate);
		int month = lastSeason.getMonthValue();
		if (month != 6 && month != 12) {
			return getLastEndDateOfSeason(lastSeason);
		}
		return lastSeason;
	}

	/**
	 * 获取指定日期当前季度的最后一天
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getLastDayOfQuarter(LocalDateTime localDate) {
		int quarter = getSeasonIndex(localDate);
		int year = localDate.getYear();
		return LocalDateTime.of(year, 3 * (quarter), 1, 0, 0, 0).with(TemporalAdjusters.lastDayOfMonth());
	}

	/**
	 * 两个日期之间天数
	 *
	 * @param localDateTime1
	 *            最近的日期, 结束日期
	 * @param localDateTime2
	 *            旧日期, 开始日期
	 * @return
	 */
	public static int getDuration(LocalDateTime localDateTime1, LocalDateTime localDateTime2) {
		long duration = localDateTime1.toInstant(ZoneOffset.of("+8")).toEpochMilli()
				- localDateTime2.toInstant(ZoneOffset.of("+8")).toEpochMilli();
		return (int) TimeUnit.DAYS.convert(duration, TimeUnit.MILLISECONDS);
	}

	/**
	 * 获取输入日期最近的周五（往后找）
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getNearestFriday(LocalDateTime localDate) {
		return localDate.plusDays(1).with(DayOfWeek.FRIDAY);
	}

	/**
	 * 获取n年前的日期
	 *
	 * @param localDate
	 * @param year
	 *            n年
	 * @return
	 */
	public static LocalDateTime getThisTimeLastYear(LocalDateTime localDate, int year) {
		return localDate.minusYears(year);
	}

	/**
	 * 比较两个日期的大小 如输入date1:20171101 endDate:20171105 输出：-1
	 *
	 * @param date1
	 * @param date2
	 * @return
	 */
	public static int compareDate(LocalDateTime date1, LocalDateTime date2) {
		int flag = 0;
		if (date1.isAfter(date2)) {
			flag = 1;
		} else if (date1.isBefore(date2)) {
			flag = -1;
		}
		return flag;
	}

	/**
	 * 计算两个日期相差的秒数
	 *
	 * @param date1
	 * @param date2
	 * @return
	 */
	public static long getDifferSecond(LocalDateTime date1, LocalDateTime date2) {
		Duration duration = Duration.between(date1, date2);
		return Math.abs(duration.toMillis() / 1000);
	}

	/**
	 * 将日期序列按照年月日切分
	 *
	 * @param dates
	 * @return
	 */
	public static Map<Integer, Map<Integer, List<Integer>>> groupingBy(Collection<LocalDateTime> dates) {

		if (CollectionUtils.isEmpty(dates)) {
			return null;
		}
		// 按年分组
		Map<Integer, Map<Integer, List<Integer>>> result = dates.stream().collect(Collectors.groupingBy(year -> {
			return year.getYear();
			// 按月分组
		}, Collectors.groupingBy(month -> {
			return month.getMonthValue();
			// 按月分组之后，把date转换成具体日期
		}, Collectors.collectingAndThen(Collectors.toList(),
				dayOfMonthList -> dayOfMonthList.stream().map(dayOfMonth -> {
					return dayOfMonth.getDayOfMonth();
				}).collect(Collectors.toList())))));
		return result;
	}

	/**
	 * 找到最靠近的下界下标
	 *
	 * @param beginIndex
	 * @param accordingDate
	 * @param sourceDateList
	 * @return
	 */
	public static Integer caculateIndex(int beginIndex, LocalDateTime accordingDate,
			List<LocalDateTime> sourceDateList) {
		int lastIndex = sourceDateList.size() - 1;
		while (beginIndex < lastIndex) {
			if (compareDate(accordingDate, sourceDateList.get(beginIndex)) >= 0) {
				if (compareDate(accordingDate, sourceDateList.get(beginIndex + 1)) < 0) {
					return beginIndex;
				}
			} else {
				return null;
			}
			beginIndex++;
		}
		return beginIndex;
	}

	/**
	 * 获取下个月的最后一天
	 *
	 * @param localDate
	 * @return
	 */
	public static LocalDateTime getNextMonthLastDate(LocalDateTime localDate) {
		return getLastDateOfMonth(localDate.plusMonths(1));
	}

	/**
	 * 获取两个日期相隔月数
	 *
	 * @param date1
	 * @param date2
	 * @return
	 * @throws ParseException
	 */
	public static int getMonthSpace(LocalDateTime date1, LocalDateTime date2) {
		int i = date1.getYear() - date2.getYear();
		int result = date1.getMonthValue() - date2.getMonthValue();
		result = i * 12 + result;
		return result == 0 ? 1 : Math.abs(result);
	}

	/**
	 * 获取移动任意年、月、周、日后的日期
	 *
	 * @param localDate
	 * @param years
	 * @param months
	 * @param weeks
	 * @param days
	 * @return
	 */
	public static LocalDateTime getYMWDdate(LocalDateTime localDate, int years, int months, int weeks, int days) {
		return localDate.plusYears(years).plusMonths(months).plusWeeks(weeks).plusDays(days);
	}

	/**
	 * 获取当前时间毫秒数
	 * 
	 * @return
	 */
	public static long getTimeMilli() {
		return getTimeMilli(LocalDateTime.now());
	}

	/**
	 * 获取时间毫秒数
	 *
	 * @param localDateTime
	 * @return
	 */
	public static long getTimeMilli(LocalDateTime localDateTime) {
		return localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
	}

	/**
	 * 根据毫秒数获取当前时间
	 *
	 * @param time
	 * @return
	 */
	public static LocalDateTime getLocalDateTimeByMilli(Long time) {
		Instant instant = Instant.ofEpochMilli(time);
		ZoneId zone = ZoneId.systemDefault();
		return LocalDateTime.ofInstant(instant, zone);
	}

	/**
	 * 获取评级日期 - 获取上个月的最后一天
	 *
	 * @return
	 */
	public static LocalDateTime getRankDate(LocalDateTime date) {
		return date.with(TemporalAdjusters.firstDayOfMonth()).minusDays(1);
	}

	/**
	 * 评级日期:返回季末日期或者上一个月末日期
	 * 
	 * @param date
	 * @return
	 */
	public static LocalDateTime getAnalyseDate(LocalDateTime date) {
		date = trimHms(date);
		if (DateUtils.isEndDateOfSeason(date)) {
			return date;
		}
		return DateUtils.getRankDate(date);
	}

	public static LocalDateTime transDateToLocalDateTime(Date date) {
		Instant instant = date.toInstant();
		ZoneId zoneId = ZoneId.systemDefault();
		return instant.atZone(zoneId).toLocalDateTime();
	}

	/**
	 * 获取某一年的起始日期时间
	 */
	public static LocalDateTime getYearStartTime(int year) {
		return LocalDateTime.of(year, Month.JANUARY, 1, 0, 0, 0);
	}

	/**
	 * 获取某一年的结束日期时间
	 */
	public static LocalDateTime getYearEndTime(int year) {
		return LocalDateTime.of(year, Month.DECEMBER, 31, 0, 0, 0);
	}

    /**
     * 获取某段时间的自然日
     * @param startDate
     * @param endDate
     * @return
     */
    public static List<LocalDateTime> getBetweenDates(LocalDateTime startDate, LocalDateTime endDate) {
        List<LocalDateTime> list = new ArrayList<>();

        while (startDate.isBefore(endDate)) {
            list.add(startDate);
            startDate = startDate.plusDays(1);
        }
        return list;
    }

    /**
     * 获取当前时间星期几
     * @param localDateTime
     * @return
     */
    public static String getDayOfWeek(LocalDateTime localDateTime){
        int value = localDateTime.getDayOfWeek().getValue();
        StringBuffer strWeek = new StringBuffer();
        switch (value) {
            case 1:
                strWeek.append("星期一");break;
            case 2:
                strWeek.append("星期二");break;
            case 3:
                strWeek.append("星期三");break;
            case 4:
                strWeek.append("星期四");break;
            case 5:
                strWeek.append("星期五");break;
            case 6:
                strWeek.append("星期六");break;
            case 7:
                strWeek.append("星期日");break;
            default: break;
        }
        return strWeek.toString();
    }

	/**
	 * 获取当前时间后几天的时间
	 * @param interval
	 * @param houre  小时
	 * @param minute  分
	 * @return
	 */
	public static Date getAfterDay(Integer interval, Integer houre, Integer minute) {
		// 获取当前时间
		LocalDateTime now = LocalDateTime.now();
		// 计算当前时间 +15 天，并设置时间为 10:00:00
		LocalDateTime futureDate = now
				.plusDays(interval)                  // 增加15天
				.with(LocalTime.of(houre, minute));    // 设置时间为10:00:00
		// 如果需要 Date 对象（兼容旧API）
		return Date.from(futureDate.atZone(ZoneId.systemDefault()).toInstant());
	}

	/**
	 * 获取当前时间后几天的时间
	 * @param interval
	 * @param houre  小时
	 * @param minute  分
	 * @return
	 */
	public static Date getFewDay(Date date, Integer interval, Integer houre, Integer minute) {
		// 获取当前时间
		LocalDateTime localDateTime = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
		// 计算当前时间 +15 天，并设置时间为 10:00:00
		LocalDateTime futureDate = localDateTime
				.plusDays(interval)                  // 增加15天
				.with(LocalTime.of(houre, minute));    // 设置时间为10:00:00
		// 如果需要 Date 对象（兼容旧API）
		return Date.from(futureDate.atZone(ZoneId.systemDefault()).toInstant());
	}

	/**
	 *  获取时间的年月日，时分秒为0
	 * @param date
	 * @return
	 */
	public static Date getYearMonthDayDate(Date date) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR_OF_DAY, 0); // 时分秒设置为0
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		return calendar.getTime(); // 获取调整后的时间
	}

}
