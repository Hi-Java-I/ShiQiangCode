package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.utils.DateTimeUtils;
import org.joda.time.DateTime;

import java.util.Date;

public class GregorianCalendarRuleHelper extends AbstractMutliCalendarRuleHelper {

    @Override
    protected int getMaxDayOfMonth(Date theDay) {
        return new DateTime(theDay).dayOfMonth().getMaximumValue();
    }

    @Override
    protected int getMonthFirstDayOfWeek(Date theDay) {
        return new DateTime(DateTimeUtils.theMonthFirst(theDay)).getDayOfWeek();
    }

    @Override
    protected int getMonthEndDayOfWeek(Date theDay) {
        return new DateTime(DateTimeUtils.theMonthEnd(theDay)).getDayOfWeek();
    }
}
