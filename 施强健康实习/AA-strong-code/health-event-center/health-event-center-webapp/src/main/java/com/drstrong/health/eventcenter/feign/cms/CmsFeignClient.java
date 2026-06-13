package com.drstrong.health.eventcenter.feign.cms;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.ExportTaskMqMsg;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * cms
 *
 * @author liuyi
 */
@FeignClient(name = ServiceNameConstants.CMS, url = "${feign.url.cms}")
public interface CmsFeignClient {

    @PostMapping("/inner/mq/excel/executeExportTask")
    void executeExportTask(@RequestBody ExportTaskMqMsg exportTaskMqMsg);

    @PostMapping("/inner/mq/common/adModifyClient")
    void adModifyClient(@RequestBody GeneralMessage message);
}
