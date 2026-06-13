package com.drstrong.health.third.party.customForm.service.impl;

import com.drstrong.health.third.party.customForm.plus.DoctorRemoteApiPlus;
import com.drstrong.health.third.party.customForm.service.ICustomFormThirdPartyService;
import com.drstrong.health.common.request.custom.CustomFormFillThirdPartyRequest;
import com.drstrong.health.common.response.custom.CustomFormFillThirdPartyResponse;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 表单填写记录 service impl
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:26 2025/3/11
 * @description ：表单填写记录 service impl
 */
@Service
public class CustomFormThirdPartyServiceImpl implements ICustomFormThirdPartyService {

    @Resource
    private DoctorRemoteApiPlus doctorRemoteApiPlus;


    @Override
    public CustomFormFillThirdPartyResponse saveForThirdParty(CustomFormFillThirdPartyRequest request) {
        return doctorRemoteApiPlus.saveForThirdParty(request);
    }
}
