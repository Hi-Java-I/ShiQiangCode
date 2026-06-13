package com.naiterui.ehp.bs.cms.modules.user.remote;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.finance.model.request.SendLogRequest;
import com.drstrong.health.finance.model.request.UpdateTaxStatusRequest;
import com.drstrong.health.finance.model.response.AuditStatusResponse;
import com.drstrong.health.finance.model.response.TaxStatusResponse;
import com.drstrong.health.finance.remote.api.SettlementApi;
import com.drstrong.health.finance.remote.api.TaxStatusRemoteApi;
import com.drstrong.health.user.api.TreasurerFacade;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/20
 */
@Slf4j
@Component
public class TreasurerRemotePlus {

    @Resource
    private TreasurerFacade treasurerFacade;

    public String add(String erpId, Integer accountStatus) {
        try {
            Result<Void> result = treasurerFacade.add(erpId, accountStatus);
            if (result.isSuccess()) {
                log.error("[用户服务调用成功:treasurerFacade - add] erpId:{}, accountStatus:{}", erpId, accountStatus);
                return StrUtil.EMPTY;
            } else {
                log.error("[用户服务调用失败:treasurerFacade - add] erpId:{}, accountStatus:{} ， error:{}", erpId, accountStatus, result.getMsg());
                return result.getMsg();
            }
        } catch (Exception e) {
            log.error("[用户服务调用异常:treasurerFacade - add]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
