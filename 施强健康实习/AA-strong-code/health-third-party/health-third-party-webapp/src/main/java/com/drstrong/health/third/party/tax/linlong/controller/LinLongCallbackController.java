package com.drstrong.health.third.party.tax.linlong.controller;

import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.tax.linlong.request.LinLongContractReceiveRequest;
import com.drstrong.health.third.party.model.tax.linlong.request.TaxReceiveRequest;
import com.drstrong.health.third.party.tax.service.ITaxService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.ArrayList;
import java.util.List;


/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/17 17:37
 */
@RestController
@RequestMapping("/callback/linlong")
@Slf4j
@Valid
public class LinLongCallbackController {
    @Resource(name = "linLongTaxServiceImpl")
    private ITaxService linLongTaxServiceImpl;

    @Value("${lin-long.callback.tax:true}")
    private Boolean taxSwitch;

    @Value("${lin-long.callback.contract:true}")
    private Boolean contractSwitch;

    @PostMapping("/contract/receive")
    public Result<Void> linLongContractReceive(@RequestBody List<LinLongContractReceiveRequest> contractReceiveRequestList) {
        log.info("[霖拢云]接收到三方合同收取回调， param: {}", JSON.toJSONString(contractReceiveRequestList));
        if (Boolean.TRUE.equals(contractSwitch)) {
            linLongTaxServiceImpl.linLongContractReceive(contractReceiveRequestList);
        }
        return Result.success();
    }

    @PostMapping("/tax/receive")
    public Result<Void> linLongTaxReceive(@RequestBody List<TaxReceiveRequest> taxReceiveRequestList) {
        log.info("[霖拢云]接收到三方税务状态回调， param: {}", JSON.toJSONString(taxReceiveRequestList));
        if (Boolean.TRUE.equals(taxSwitch)) {
            linLongTaxServiceImpl.linLongTaxReceive(taxReceiveRequestList);
        }
        return Result.success();
    }
}
