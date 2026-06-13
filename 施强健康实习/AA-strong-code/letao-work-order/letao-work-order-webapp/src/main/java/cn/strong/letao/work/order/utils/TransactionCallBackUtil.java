package cn.strong.letao.work.order.utils;

import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 事务回调工具
 * @Author: zsy
 * @Date: 2024/8/20 18:05
 */
public class TransactionCallBackUtil {

    public static void execute(CallBackAction callBackAction) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    callBackAction.callBack();
                }

            });
        }else {
            callBackAction.callBack();
        }
    }
}