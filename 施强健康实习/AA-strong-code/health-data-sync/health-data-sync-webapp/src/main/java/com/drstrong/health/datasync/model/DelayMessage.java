package com.drstrong.health.datasync.model;

import java.util.concurrent.Delayed;
import java.util.concurrent.TimeUnit;

public class DelayMessage<T> implements Delayed {

    private static final int MINUS_ONE = -1;

    private final long time;
    private final T task;

    /**
     * @param timeout 毫秒
     * @param t       T extends Runnable
     */
    public DelayMessage(long timeout, T t) {
        this.time = System.nanoTime() + timeout;
        this.task = t;
    }

    /**
     * 返回与此对象相关的剩余延迟时间，以给定的时间单位表示
     */
    @Override
    public long getDelay(TimeUnit unit) {
        return unit.convert(this.time - System.nanoTime(), TimeUnit.NANOSECONDS);
    }

    @Override
    public int compareTo(Delayed delayed) {
        // 过期时间长的放置在队列尾部
        if (this.getDelay(TimeUnit.MICROSECONDS) > getDelay(TimeUnit.MICROSECONDS)) {
            return 1;
        }
        // 过期时间短的放置在队列头
        if (this.getDelay(TimeUnit.MICROSECONDS) < getDelay(TimeUnit.MICROSECONDS)) {
            return -1;
        }
        return 0;

    }

    public T getTask() {
        return this.task;
    }

    @Override
    public int hashCode() {
        return task.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        return task.equals(obj);
    }

}
