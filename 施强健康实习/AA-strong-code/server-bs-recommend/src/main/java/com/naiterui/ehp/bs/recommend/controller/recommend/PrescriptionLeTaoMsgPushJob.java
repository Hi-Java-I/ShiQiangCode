package com.naiterui.ehp.bs.recommend.controller.recommend;

import com.naiterui.ehp.bs.recommend.service.prescription.IPrescriptionService;
import com.xxl.job.core.biz.model.ReturnT;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author huangpeng
 * @description 每隔四小时推送协定方初次使用的消息到乐桃
 * @since 2024/5/10
 */
@Slf4j
@RestController
@RequestMapping("/inner/timedTask/prescription")
public class PrescriptionLeTaoMsgPushJob {

    @Resource
    private IPrescriptionService prescriptionService;

    @RequestMapping("/leTaoMsgPushJob")
    public ReturnT<String> prescriptionLeTaoMsgPushJob() {
        log.info("start running batchAyncInventoryJob task");
        try {
            prescriptionService.prescriptionLeTaoMsgPushJob();
        } catch (Exception e) {
            log.info("prescriptionLeTaoMsgPushJob fail", e);
            return ReturnT.FAIL;
        }
        log.info("running prescriptionLeTaoMsgPushJob task success");
        return ReturnT.SUCCESS;
    }
}
