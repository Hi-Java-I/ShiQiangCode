package com.drstrong.health.eventcenter.feign.eventtrace;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordAddRequest;
import com.drstrong.health.eventtrace.model.event.request.BusinessEventRecordListRequest;
import com.drstrong.health.eventtrace.model.event.response.BusinessEventRecordResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 业务埋点记录远程接口
 *
 * @Author ：leonis wu
 * @Date ： Created in 10:53 2024/8/23
 * @Description：业务埋点记录远程接口
 * @Modified By：
 */
@FeignClient(
        name = "health-event-trace",
        path = "/inner/business/event-record",
        contextId = "eventTrace",
        url = "${health-event-trace.url:}"
)
public interface BusinessEventRecordRemoteApi {
    @GetMapping({"/list"})
    Result<List<BusinessEventRecordResponse>> getBusinessEventRecordList(@RequestBody BusinessEventRecordListRequest listRequst);

    @PostMapping({"/pre-save"})
    Result<Boolean> preSaveBusinessEventRecord(@RequestBody BusinessEventRecordAddRequest addRequest);

    @PostMapping({"/pre-batchSave"})
    Result<Boolean> preBatchSaveBusinessEventRecord(@RequestBody List<BusinessEventRecordAddRequest> addRequests);

    @PostMapping({"/save"})
    Result<BusinessEventRecordResponse> saveBusinessEventRecord(@RequestBody BusinessEventRecordAddRequest addRequest);
}
