package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.utils.Lunar;
import cn.strong.letao.work.task.calendar.utils.LunarMap;
import org.joda.time.DateTime;

import java.util.Date;

public class LunarMonthlyRule extends AbstractMonthlyRule {

    public LunarMonthlyRule(RepeatEvent calendar) {
        super(calendar);
        this.ruleHelper = new LunarCalendarRuleHelper();
    }

    @Override
    protected Date getNextMonthFirst(Date theDay) {
        Lunar theDayL = new Lunar(theDay).nextMonthFirst();
        return new DateTime(LunarMap.getDate(theDayL)).toDate();
    }

    @Override
    protected Date getNextOccurMonthFirst(Date theDay) {
        Lunar theDayL = new Lunar(theDay);
        Lunar nextOccurMonthFirstL =
                new Lunar(theDayL.getYear(), theDayL.getMonth(), 1, theDayL.isLeap());
        return new DateTime(LunarMap.getDate(nextOccurMonthFirstL)).withMillisOfDay(getStartTime() * 60 * 1000).toDate();
    }

    @Override
    public Date computeTheLastCountOccurDate() {
        return null;
    }
}
