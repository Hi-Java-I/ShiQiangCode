package com.drstrong.health.im.job;

import com.drstrong.health.im.service.IMessageService;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;


@Slf4j
@Component
public class BatchSendMsgJob {

    @Resource
    private IMessageService messageService;


    @XxlJob("batchSendMsgJob")
    public ReturnT<String> batchSendMsgJob(String param) {
        // 校验权限
        if (!"B1PUcsJNkgSVfojG".equals(param)) {
            log.error("param={}, 校验身份失败", param);
            return ReturnT.FAIL;
        }
        // 设置线程名
        String originalName = Thread.currentThread().getName();
        try {
            Thread.currentThread().setName("batchSendMsgJob");
            long begin = System.currentTimeMillis();
            log.info("task running batchSendMsgJob begin. /batch/sendMsg batchSendMsg");
            boolean result = messageService.batchSendMsgJob();
            log.info("task running batchSendMsgJob end. result={}, /batch/sendMsg batchSendMsg 耗时cost={}ms", result, System.currentTimeMillis() - begin);
            return ReturnT.SUCCESS;
        } finally {
            Thread.currentThread().setName(originalName);
        }

    }
}
