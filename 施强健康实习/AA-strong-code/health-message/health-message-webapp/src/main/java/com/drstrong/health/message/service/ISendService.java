package com.drstrong.health.message.service;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public interface ISendService {
    ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(
            2, 8, 60, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(1000)
            , new ThreadPoolExecutor.DiscardOldestPolicy()
    );
    /**
     * 是否启用
     *
     * @return true/false
     */
    boolean enabled();

    /**
     * 同步发送消息
     *
     * @param message 消息
     */
    void send(Integer msgType, String message);

    /**
     * 异步发送消息
     *
     * @param message 消息
     */
    default void sendAsync(Integer msgType, String message) {
        EXECUTOR.submit(() -> send(msgType, message));
    }
}
