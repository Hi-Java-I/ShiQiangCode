package com.drstrong.health.third.party.tax.linlong.remote;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserContractFacade;
import com.drstrong.health.user.dto.request.contract.ContractReceiveRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/21 0:15
 */
@Component
@Slf4j
public class UcUserContractFacadePlus {
    @Resource
    private UcUserContractFacade ucUserContractFacade;

    public void contractReceive(List<ContractReceiveRequest> contractReceiveRequestList) {
        if (CollUtil.isEmpty(contractReceiveRequestList)) {
            return;
        }
        try {
            Result<Void> voidResult = ucUserContractFacade.contractReceive(contractReceiveRequestList);
            if (!voidResult.isSuccess()) {
                log.error("[调用用户服务接收合同状态失败], params:{}, result:{}", contractReceiveRequestList, voidResult);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[调用用户服务接收合同状态失败]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
