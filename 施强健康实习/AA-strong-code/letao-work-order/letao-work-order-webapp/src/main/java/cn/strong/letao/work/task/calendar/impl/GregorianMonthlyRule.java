package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.utils.DateTimeUtils;

import java.util.Date;

public class GregorianMonthlyRule extends AbstractMonthlyRule {

    public GregorianMonthlyRule(RepeatEvent calendar) {
        super(calendar);
    }

    @Override
    protected Date getNextOccurMonthFirst(Date offsetDate) {
        Date startDateTime = getStartDateTime();
        Date theMonthFirst = DateTimeUtils.theMonthFirst(startDateTime);
        int periodMonths =
                DateTimeUtils.periodMonths(DateTimeUtils.clearTime(theMonthFirst), offsetDate);
        int nextMonthIndex =
                periodMonths % getInterval() == 0 ? periodMonths : periodMonths + getInterval()
                        - periodMonths % getInterval();
        return DateTimeUtils.plusMonths(theMonthFirst, nextMonthIndex);
    }

    @Override
    protected Date getNextMonthFirst(Date offsetDate) {
        return DateTimeUtils
                .theNextMonthFirst(offsetDate);
    }

    @Override
    public Date computeTheLastCountOccurDate() {
        int months = (getCount() - 1) * getInterval();
        return DateTimeUtils.theMonthEnd(DateTimeUtils.plusMonths(getStartDateTime(), months));
    }

}
