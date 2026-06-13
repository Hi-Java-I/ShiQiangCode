package com.drstrong.health.order.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @ClassName: AsyncEventThreadConfig
 * @Author:fant
 * @Description: 异步线程池配置类
 * @Date:Create in 16:00 2021/12/19
 * @version: V1.0
 */
@Configuration
@EnableAsync
@Slf4j
public class AsyncEventThreadConfig {


    /**
     * todo 线程池配置参数需要后期优化
     * @return
     */
    @Bean(name = "orderInfoToMongoTaskExecutor")
    public Executor orderInfoToMongoExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(6);
        executor.setQueueCapacity(300);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("orderInfoToMongoThread-");
        executor.setRejectedExecutionHandler(new OrderAsyncDiscardPolicy("orderInfoToMongo"));
        return executor;
    }


    /**
     * todo 线程池配置参数需要后期优化
     * @return
     */
    @Bean(name = "orderUpdateToMongoExecutor")
    public Executor orderUpdateToMongoExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(6);
        executor.setQueueCapacity(300);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("orderUpdateToMongoThread-");
        executor.setRejectedExecutionHandler(new OrderAsyncDiscardPolicy("orderUpdateToMongo"));
        return executor;
    }


    /**
     * todo 线程池配置参数需要后期优化
     * @return
     */
    @Bean(name = "sendChineseOrderDepositExecutor")
    public Executor sendChineseOrderDepositExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(3);
        executor.setMaxPoolSize(6);
        executor.setQueueCapacity(300);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("sendChineseOrderDepositThread-");
        executor.setRejectedExecutionHandler(new OrderAsyncDiscardPolicy("sendChineseOrderDeposit"));
        return executor;
    }



    public class OrderAsyncDiscardPolicy implements RejectedExecutionHandler {
        private String taskName;

        OrderAsyncDiscardPolicy() {
        }

        OrderAsyncDiscardPolicy(String taskName) {
            this.taskName = taskName;
        }

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            log.info(taskName + " is rejected,queue:[{}],poolSize:[{}],active:[{}]", executor.getQueue().size(), executor.getPoolSize(), executor.getActiveCount());
            //todo 发送记录至错误信息表
        }
    }

}
