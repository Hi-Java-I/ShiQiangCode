package com.naiterui.ehp.bs.emr.mq.controller;


import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.AutoSupplementMedicalRecordMsg;
import com.naiterui.ehp.bs.emr.mq.service.EmrMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/inner/mq/emr")
public class EmrMqController {

    @Autowired
    private EmrMqService emrMqService;


    @PostMapping("/autoSupplementMedicalRecord")
    public void autoSupplementMedicalRecord(@RequestBody AutoSupplementMedicalRecordMsg msg) {
        log.info("【{}】---【事件中心回调】---【自动默认14天为复诊日并提交确认】---请求体：{}", msg.getMessageId(), JSON.toJSONString(msg));
        emrMqService.autoSupplementMedicalRecord(msg);
        log.info("【{}】---【事件中心回调】---【自动默认14天为复诊日并提交确认】---结束", msg.getMessageId());
    }
}
