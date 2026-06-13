package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.UserContractListQueryRequest;
import com.drstrong.health.user.dto.request.ContractSyncJobRequest;
import com.drstrong.health.user.service.activity.IActivityProjectManageService;
import com.drstrong.health.user.service.contract.IUcUserContractService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/21 20:12
 */
@RestController
@RequestMapping("/inner/timedTask")
@Slf4j
public class TimeTaskController {
    @Resource
    private IUcUserContractService ucUserContractService;

    @Resource
    private IActivityProjectManageService activityProjectManageService;

    @Value("${init.contract.interval:100}")
    private Integer initContractInterval;

    @PostMapping("/contractSyncJob")
    public Result<Void> contractSyncJob(@RequestBody ContractSyncJobRequest contractSyncJobRequest) {
        ucUserContractService.contractSyncJob(contractSyncJobRequest);
        return Result.success();
    }

    @PostMapping("/contractSyncJob/single")
    public Result<Void> contractSyncSingle(@RequestBody UserContractListQueryRequest contractSyncJobRequest) {
        ucUserContractService.contractSyncSingle(contractSyncJobRequest);
        return Result.success();
    }

    @PostMapping("/facialRecognitionSyncJob")
    public Result<Void> facialRecognitionSyncJob() {
        ucUserContractService.facialRecognitionSyncJob();
        return Result.success();
    }

//    @PostMapping("/contractSyncJob/init")
//    public Result<Void> contractSyncInit(@RequestBody List<UserContractListQueryRequest> list) {
//        if (CollUtil.isNotEmpty(list)) {
//            log.info("接收到初始化数据共{}条", list.size());
//            list.forEach(x -> {
//                try {
//                    Thread.sleep(initContractInterval);
//                } catch (InterruptedException e) {
//                    e.printStackTrace();
//                }
//                ucUserContractService.contractSyncInit(x);
//            });
//            log.info("完成初始化数据共{}条", list.size());
//        }
//        return Result.success();
//    }
//
//
//    @PostMapping("/contractSyncJob/reset")
//    public Result<Void> reset(@RequestParam("createdAt") String createdAt) {
//        ucUserContractService.delete(createdAt);
//        return Result.success();
//    }

    /**
     * 更新活动项目状态
     *
     * @return
     */
    @PostMapping("/activityProjectStatus")
    public Result<Void> activityProjectStatus() {
        activityProjectManageService.activityProjectStatus();
        return Result.success();
    }
}
