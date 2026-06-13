package com.drstrong.health.third.party.customForm.remote;

import cn.strong.common.base.Result;
import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.third.party.config.RouteFeignHeaderConfig;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author: zsy
 * @Date: 2024/10/16 20:16
 */
@FeignClient(value = ServiceNameConstants.DOCTOR, url = "${feign.url.doctor}", configuration = RouteFeignHeaderConfig.class)
public interface DoctorRemoteApi {

    @PostMapping("/inner/cure/survey/saveForThirdParty")
    Result<CustomFormFillThirdPartyResponse> saveForThirdParty(@RequestBody CustomFormFillThirdPartyRequest request);
}
