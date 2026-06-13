package com.naiterui.ehp.bs.cms.modules.excel.mq.controller;

import com.alibaba.fastjson.JSON;

import com.naiterui.ehp.bs.cms.modules.excel.service.IExcelService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.drstrong.health.common.mq.ExportTaskMqMsg;

import javax.annotation.Resource;

/**
 * @Author: liuyi
 * @CreateTime: 2024-09-03
 * @Description: MQ
 * @Version: 1.0
 */
@Slf4j
@RestController
@RequestMapping("/inner/mq/")
public class MqController {

    @Resource
    private IExcelService excelService;

    /**
     * 消费回调异步处理excel表格
     *
     * @param exportTaskMqMsg
     */
    @PostMapping("/excel/executeExportTask")
    public void executeExportTask(@RequestBody ExportTaskMqMsg exportTaskMqMsg) {
        log.info("【{}】---【事件中心回调】---【异步处理excel表格】---请求体：{}", exportTaskMqMsg.getMessageId(), JSON.toJSONString(exportTaskMqMsg));
        excelService.executeExportTask(exportTaskMqMsg);
        log.info("【{}】---【事件中心回调处理成功】---异步处理excel表格成功！message={}", exportTaskMqMsg.getMessageId(), JSON.toJSONString(exportTaskMqMsg));
    }
}
