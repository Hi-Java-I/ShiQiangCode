package com.drstrong.health.third.party.erp.strong.service;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.finance.model.request.OrgChangeRequest;
import com.drstrong.health.third.party.erp.strong.remote.BaseSalesRemoteApiPlus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/2/7 20:27
 */
@Slf4j
@Service
public class ErpNoticeServiceImpl implements IErpNoticeService {
    @Resource
    private BaseSalesRemoteApiPlus baseSalesRemoteApiPlus;

    @Override
    public void employeeOrganizationChange(OrgChangeRequest orgChangeRequest) {
        Ensure.that(orgChangeRequest).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        baseSalesRemoteApiPlus.preProcess(orgChangeRequest);
    }
}
