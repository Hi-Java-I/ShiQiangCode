package com.drstrong.health.eventcenter.feign.finance;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.mq.EffectiveScanAuditMqMsg;
import com.drstrong.health.common.mq.ScanCodeRewardMqMsg;
import com.drstrong.health.common.mq.workOrder.PolicyEffectiveTaskMqMsg;
import com.drstrong.health.eventtrace.mq.model.GeneralMessage;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.finance.mq.model.HisTradeCheckMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/9 15:01
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FINANCE, url = "${feign.url.finance}")
public interface FinanceClient {
    @PostMapping("/inner/baseSales/processBaseSales")
    void processBaseSales(@RequestBody OrgChangeRequest orgChangeRequest);

    @PostMapping("/inner/baseSales/processBaseSalesList")
    void processBaseSalesList(@RequestBody List<OrgChangeRequest> orgChangeRequestList);

    @PostMapping(value = "/inner/mq/finance/hisTradeCheck")
    void hisTradeCheck(@RequestBody HisTradeCheckMessage hisTradeCheckMessage);

    @PostMapping(value = "/inner/mq/finance/systemEffectiveScanAudit")
    void systemEffectiveScanAudit(@RequestBody EffectiveScanAuditMqMsg message);

    @PostMapping(value = "/inner/mq/finance/calculateTrigger")
    void calculateTrigger(@RequestBody GeneralMessage message);

    @PostMapping(value = "/inner/mq/finance/policy/effectiveTask")
    void policyEffectiveTask(@RequestBody PolicyEffectiveTaskMqMsg message);

    @PostMapping(value = "/inner/mq/finance/determineScanCodeReward")
    void newDataEffectiveScan(ScanCodeRewardMqMsg message);
}
