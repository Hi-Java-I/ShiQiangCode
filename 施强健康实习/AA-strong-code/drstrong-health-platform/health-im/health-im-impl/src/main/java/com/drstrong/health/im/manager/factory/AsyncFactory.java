package com.drstrong.health.im.manager.factory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.TimerTask;

/**
 * 异步工厂（产生任务用）
 */
public class AsyncFactory
{
    private static final Logger sys_user_logger = LoggerFactory.getLogger("sys-user");


    /**
     * 操作日志记录
     * 
     * @param object 操作日志信息
     * @return 任务task
     */
    public static TimerTask doSomething(final Object object)
    {
        return new TimerTask()
        {
            @Override
            public void run()
            {
                // do Something
            }
        };
    }

}
