package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.utils.Lunar;
import cn.strong.letao.work.task.calendar.utils.LunarMap;
import org.joda.time.DateTime;

import java.util.Date;

public class LunarYearlyRule extends AbstractYearlyRule {

    public LunarYearlyRule(RepeatEvent calendar) {
        super(calendar);
    }


    @Override
    protected Date getNextYearFirst(Date theDay) {
        Lunar theDayL = new Lunar(theDay);
        return new DateTime(LunarMap.getDate(new Lunar(theDayL.getYear() + 1, 1, 1, false))).toDate();
    }

    @Override
    protected Date getNextYearMonthFirst(Date theDay) {
        Lunar theDayL = new Lunar(theDay);
        int year = theDayL.getYear() + 1;
        int month = getByMonthSet().iterator().next();
        Lunar theNextYearMonthFirstL = new Lunar(year, month, 1, false);
        return new DateTime(LunarMap.getDate(theNextYearMonthFirstL)).withMillisOfDay(getStartTime() * 60 * 1000).toDate();

    }

    @Override
    public Date computeTheLastCountOccurDate() {
        return null;
    }


}
