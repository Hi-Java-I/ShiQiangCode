package com.naiterui.ehp.bs.cms.modules.settlement.service;

import com.drstrong.health.finance.model.request.SettlementAccountRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/17
 */
public interface ISettlementService {

    void accountExport(SettlementAccountRequest settlementAccountRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;
}
