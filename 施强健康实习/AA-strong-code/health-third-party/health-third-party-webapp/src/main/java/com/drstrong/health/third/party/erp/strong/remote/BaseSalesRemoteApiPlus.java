package com.drstrong.health.third.party.erp.strong.remote;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.finance.remote.api.BaseSalesRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/8 16:09
 */
@Component
@Slf4j
public class BaseSalesRemoteApiPlus {
    @Resource
    private BaseSalesRemoteApi baseSalesRemoteApi;

    public void preProcess(OrgChangeRequest orgChangeRequest) {
        Ensure.that(orgChangeRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Result<Void> result = baseSalesRemoteApi.preProcess(orgChangeRequest);
        if (null == result || Boolean.FALSE.equals(result.isSuccess())) {
            throw new BusinessException(Optional.ofNullable(result).map(Result::getMsg).orElse(ResultStatus.ERROR.getMessage()));
        }
    }
}
