package cn.strong.letao.work.task.calendar.impl;

import cn.strong.letao.work.task.calendar.RepeatEvent;
import cn.strong.letao.work.task.calendar.Rule;
import org.joda.time.DateTime;

import java.util.Date;

public abstract class AbstractRule implements Rule {

    protected RepeatEvent calendar;

    public AbstractRule(final RepeatEvent calendar) {
        this.calendar = calendar;
    }

    /**
     * 返回事件发生的开始日期, 不包括时间信息
     */
    public Date getStartDate() {
        return new DateTime(calendar.getStartDate()).withMillisOfDay(0).toDate();
    }

    /**
     * 返回事件发生的结束日期, 不包括时间信息
     */
    public Date getEndDate() {
        return new DateTime(calendar.getEndDate()).withMillisOfDay(0).toDate();
    }

    /**
     * 返回事件发生的开始时间, 以一天的分钟为单位时间,如 早上8:30,则返回 510
     */
    public Integer getStartTime() {
        return new DateTime(calendar.getStartDate()).getMinuteOfDay();
    }

    /**
     * 返回事件发生的结束时间, 以一天的分钟为单位时间,如 早上8:30,则返回 510
     */
    public Integer getEndTime() {
        return new DateTime(calendar.getEndDate()).getMinuteOfDay();
    }

    /**
     * 返回事件发生的开始日期和时间
     */
    public Date getStartDateTime() {
        return calendar.getStartDate();
    }

}
