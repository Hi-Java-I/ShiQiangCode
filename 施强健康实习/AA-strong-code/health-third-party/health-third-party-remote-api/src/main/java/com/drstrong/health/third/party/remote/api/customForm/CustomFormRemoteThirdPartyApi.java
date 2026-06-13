package com.drstrong.health.third.party.remote.api.customForm;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 动态表单填写记录 remoteApi
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:54 2025/3/11
 * @description ：动态表单填写记录 remoteApi
 */
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/custom-form")
public interface CustomFormRemoteThirdPartyApi {

    /**
     * 表单填写记录，三方调用
     * @param request
     * @return
     */
    @PostMapping(value = "/saveForThirdParty")
    Result<CustomFormFillThirdPartyResponse> saveForThirdParty(@RequestBody CustomFormFillThirdPartyRequest request);

}
