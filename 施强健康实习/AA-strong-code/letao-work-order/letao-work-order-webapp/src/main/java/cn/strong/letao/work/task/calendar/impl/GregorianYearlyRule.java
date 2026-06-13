package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.utils.DateTimeUtils;
import org.joda.time.DateTime;

import java.util.Date;

public class GregorianYearlyRule extends AbstractYearlyRule {

    public GregorianYearlyRule(RepeatEvent calendar) {
        super(calendar);
    }


    @Override
    protected Date getNextYearFirst(Date offsetDate) {
        return DateTimeUtils
                .theNextYearFirst(offsetDate);
    }

    @Override
    protected Date getNextYearMonthFirst(Date offsetDate) {
        DateTime offSetDt = new DateTime(offsetDate);
        DateTime startTime = new DateTime(getStartDateTime());
        int year = offSetDt.getYear() + (offSetDt.getYear() - startTime.getYear()) % getInterval();
        int month = getByMonthSet().iterator().next();

        return new DateTime(year, month, 1, getStartTime() / 60, getStartTime() % 60).toDate();
    }

    @Override
    public Date computeTheLastCountOccurDate() {
        int years = (getCount() - 1) * getInterval();
        return DateTimeUtils.theYearEnd(DateTimeUtils.plusYears(getStartDateTime(), years));
    }


}
