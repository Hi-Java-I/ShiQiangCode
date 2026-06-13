package com.drstrong.health.third.party.customForm.service;

import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;

/**
 * 表单填写service
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:22 2025/3/11
 * @description ：表单填写service
 */
public interface ICustomFormThirdPartyService {

    CustomFormFillThirdPartyResponse saveForThirdParty(CustomFormFillThirdPartyRequest request);
}
