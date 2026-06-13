package com.drstrong.health.third.party.esign.asign.controller;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.esign.asign.service.IAsignService;
import com.drstrong.health.third.party.model.esign.asign.request.AsignNotifyResultRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author gujiadi@cnstrong.cn
 * @date 2022/9/19
 */
@RestController
@RequestMapping("/callback/asign")
public class AsignCallbackController {

    @Autowired
    private IAsignService asignService;

    /**
     * 爱签签署结果回调通知
     * {"action":"signCompleted","contractNo":"c123","status":"2","signTime":"2019-10-15 12:10:05","timestamp":12345678912,"validityTime":"2019-10-19 12:10:05"}
     */
    @RequestMapping("/contract/receive")
    public String signResult(AsignNotifyResultRequest paramVO) throws BusinessException {
        return asignService.signResult(paramVO);
    }

}
