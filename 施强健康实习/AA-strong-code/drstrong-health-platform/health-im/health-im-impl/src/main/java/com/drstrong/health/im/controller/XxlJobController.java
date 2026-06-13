package com.drstrong.health.im.controller;

import com.drstrong.health.im.job.BatchSendMsgJob;
import com.drstrong.health.im.job.PrivateGroupRemoveJob;
import com.drstrong.health.im.service.IXxlJobService;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/8/9
 */
@RestController
@Slf4j
@RequestMapping("/inner/timedTask/im")
public class XxlJobController {

    @Autowired
    private IXxlJobService xxlJobService;

    @Autowired
    private PrivateGroupRemoveJob privateGroupRemoveJob;

    @Autowired
    private BatchSendMsgJob batchSendMsgJob;

    @RequestMapping("/privateGroupRemoveJob")
    public ReturnT<String> privateGroupRemoveJob(@RequestParam String param) {
        return privateGroupRemoveJob.privateGroupRemoveJob(param);
    }

    @RequestMapping("/batchSendMsgJob")
    public ReturnT<String> batchSendMsgJob(@RequestParam("param") String param) {
        return batchSendMsgJob.batchSendMsgJob(param);
    }

    @RequestMapping("/retryMsgCallback")
    public ReturnT<String> retryMsgCallback(@RequestParam("param") String param) {
        // 校验权限
        if (!"B1PUcsJNkgSVfojG".equals(param)) {
            log.error("param={}, 校验身份失败", param);
            return ReturnT.FAIL;
        }
        // 设置线程名
        String originalName = Thread.currentThread().getName();
        try {
            Thread.currentThread().setName("retryMsgCallback");
            long begin = System.currentTimeMillis();
            log.info("task running retryMsgCallback begin.");
            xxlJobService.retryMsgCallback();
            log.info("task running retryMsgCallback end. retryMsgCallback 耗时cost={}ms", System.currentTimeMillis() - begin);
            return ReturnT.SUCCESS;
        } finally {
            Thread.currentThread().setName(originalName);
        }
    }

}
