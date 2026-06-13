package com.naiterui.ehp.bs.cms.modules.mq.plus;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.eventtrace.model.inter.request.InterfaceCallRecordAddRequest;
import com.drstrong.health.eventtrace.model.inter.request.InterfaceCallRecordUpdateRequest;
import com.drstrong.health.eventtrace.model.inter.response.InterfaceCallRecordResponse;
import com.drstrong.health.eventtrace.remote.api.InterfaceCallRecordRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/11 16:32
 */
@Component
@Slf4j
public class InterfaceCallRecordFacadePlus {

    @Resource
    private InterfaceCallRecordRemoteApi interfaceCallRecordRemoteApi;

    public InterfaceCallRecordResponse updateInterfaceCallRecord(InterfaceCallRecordUpdateRequest updateRequest) {
        try {
            Result<InterfaceCallRecordResponse> result = interfaceCallRecordRemoteApi.updateInterfaceCallRecord(updateRequest);
            if (null != result && Boolean.TRUE.equals(result.isSuccess())) {
                return result.getData();
            } else {
                log.error("更新接口调用记录，updateRequest：{}，result：{}", updateRequest, result);
            }
        } catch (Exception e) {
            log.error("更新接口调用记录", e);
        }
        return null;
    }
}
