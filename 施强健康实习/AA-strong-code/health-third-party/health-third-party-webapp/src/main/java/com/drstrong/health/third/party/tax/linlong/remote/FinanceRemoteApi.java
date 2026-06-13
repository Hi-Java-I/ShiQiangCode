package com.drstrong.health.third.party.tax.linlong.remote;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.TaxStatusRequest;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 21:25
 */
@Component
@Slf4j
public class FinanceRemoteApi {
    @Resource
    private TaxStatusRemoteApi taxStatusRemoteApi;

    public void taxStatusReceive(List<TaxStatusRequest> taxStatusRequestList) {
        if (CollUtil.isEmpty(taxStatusRequestList)) {
            return;
        }
        try {
            Result<Void> voidResult = taxStatusRemoteApi.taxStatusReceive(taxStatusRequestList);
            if (!voidResult.isSuccess()) {
                log.error("[调用财务服务失败], params:{}, result:{}", taxStatusRequestList, voidResult);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[调用财务服务失败]", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
