package com.drstrong.health.third.party.customForm.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.customForm.service.ICustomFormThirdPartyService;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import com.drstrong.health.third.party.remote.api.customForm.CustomFormRemoteThirdPartyApi;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 动态表单三方controller
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:04 2025/3/11
 * @description ：动态表单三方controller
 */
@RestController
@RequestMapping(value = "/inner/custom-form")
public class CustomFormThirdPartyController implements CustomFormRemoteThirdPartyApi {

    @Resource
    private ICustomFormThirdPartyService customFormThirdPartyService;


    @Override
    public Result<CustomFormFillThirdPartyResponse> saveForThirdParty(CustomFormFillThirdPartyRequest request) {
        return Result.success(customFormThirdPartyService.saveForThirdParty(request));
    }
}
