package com.drstrong.health.eventcenter.feign.datasync;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.datasync.mq.model.CloudCanalMqBaseModel;
import com.drstrong.health.datasync.mq.model.SyncDataMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = ServiceNameConstants.HEALTH_DATA_SYNC,url = "${feign.url.data-sync}")
public interface DataSyncFeignClient {

    @PostMapping("/inner/data-sync/hainan/cloud-canal-sync")
    void haiNanDataCouldCanalSyncConsumer(@RequestBody CloudCanalMqBaseModel message);

    @PostMapping("/inner/data-sync/hainan/copy-sync")
    void haiNanDataCopySyncConsumer(@RequestBody SyncDataMessage message);

    @PostMapping("/inner/data-sync/hainan/hm-sync")
    void haiNanSyncHmConsumer(@RequestBody SyncDataMessage message);
}

