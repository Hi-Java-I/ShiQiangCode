package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.PatientNoticeRequest;
import com.drstrong.health.user.api.UcUserInnerFacade;
import com.drstrong.health.user.handler.PatientNoticeRecordHandler;
import com.drstrong.health.user.service.ucenter.IThirdPartyUserStatusService;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@RestController
@Api(tags = "用户中心客户端")
@RequestMapping("/inner/user")
public class UcUserInnerController implements UcUserInnerFacade {

    @Resource
    private IThirdPartyUserStatusService thirdPartyUserStatusService;

    @Resource
    private PatientNoticeRecordHandler patientNoticeRecordHandler;

    @Override
    public Result<Void> taxDealThirdRegister(@RequestBody List<Long> ucUserIds) {
        thirdPartyUserStatusService.taxDealThirdRegister(ucUserIds);
        return Result.success();
    }

    @PostMapping({"/patientNotice/reSend/noneAccept"})
    public Result<Void> resendPatientNoticeNoneAccept(@RequestBody PatientNoticeRequest request) {
        String result = patientNoticeRecordHandler.resendPatientNoticeNoneAccept(request);
        return Result.success(result);
    }
}
