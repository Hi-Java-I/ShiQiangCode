package com.drstrong.health.datasync.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * mallOrder 数据校验的线程池
 *
 * @author liuqiuyi
 * @date 2022/11/28 13:55
 */
@Slf4j
@Configuration
public class MallOrderThreadPoolConfig {
	@Value("${async.executor.thread.core_pool_size}")
	private int corePoolSize;
	@Value("${async.executor.thread.max_pool_size}")
	private int maxPoolSize;
	@Value("${async.executor.thread.queue_capacity}")
	private int queueCapacity;
	@Value("${async.executor.thread.keep_alive_seconds}")
	private int keepAliveSeconds;
	@Value("${async.executor.thread.prefix}")
	private String namePrefix;

	@Bean(name = "asyncServiceExecutor")
	public Executor asyncServiceExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		// 设置核心线程数
		executor.setCorePoolSize(corePoolSize);
		// 设置最大线程数
		executor.setMaxPoolSize(maxPoolSize);
		// 设置缓冲队列大小
		executor.setQueueCapacity(queueCapacity);
		// 设置线程的最大空闲时间
		executor.setKeepAliveSeconds(keepAliveSeconds);
		// 设置线程名字的前缀
		executor.setThreadNamePrefix(namePrefix);
		// 设置拒绝策略：当线程池达到最大线程数时，如何处理新任务
		// CALLER_RUNS：在添加到线程池失败时会由主线程自己来执行这个任务
		executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
		log.info("mallOrder数据校验的线程池创建完成!");
		return executor;
	}
}