package com.drstrong.health.order.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Consumer;

/**
 * @description: Spring编程式事务工具类
 * @author: Mars
 * @date: 2021/12/24 23:10
 */
@Slf4j
@Component
public class TransactionUtil {
    @Autowired
    private PlatformTransactionManager transactionManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    /**
     * @description: 接收一个Service层需要被事务包围的方法为参数，然后给调用端返回事务结果，供调用端根据结果做相应的处理。
     * @author: Mars
     * @date: 2021/12/24 23:11
     */
    public boolean transact(Consumer<T> consumer) {
        TransactionStatus status = transactionManager.getTransaction(new DefaultTransactionDefinition());
        try {
            consumer.accept(null);
 
            transactionManager.commit(status);
            return true;
        } catch (Exception e) {
            transactionManager.rollback(status);
            e.printStackTrace();
            return false;
        }
    }

    /**
     * @description: 执行事务没有返回值，例如save、update、delete等等
     * @author: Mars
     * @date: 2021/12/25 23:29
     */
    public void transactWithoutResult(Consumer<T> consumer) {
        transactionTemplate.execute(new TransactionCallbackWithoutResult() {
            @Override
            public void doInTransactionWithoutResult(@NonNull TransactionStatus transactionStatus) {
                try {
                    consumer.accept(null);
                } catch (Exception e) {
                    log.error("transactWithoutResult出现异常", e);
                    transactionStatus.setRollbackOnly();
                }
            }
        });
    }

}