package com.naiterui.ehp.bs.cms.modules.bankCard.service;

import cn.strong.common.base.Page;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.request.BankCardUpdateRequest;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardDetailResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardInfoResponse;
import com.naiterui.ehp.bs.cms.modules.bankCard.response.BankCardResponse;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/10/26
 */
public interface IBankCardService {

    Page<BankCardResponse> bankcardList(BankCardRequest bankCardRequest);

    void bankcardExport(BankCardRequest bankCardRequest, HttpServletRequest request, HttpServletResponse response) throws Exception;

    BankCardDetailResponse bankcardDetail(Long bankCardId);

    void updateBankcard(BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException;

    BankCardInfoResponse bankcardInfo(Long bankCardId, Long doctorId) throws BusinessException;

    void addBankcard(BankCardUpdateRequest bankCardUpdateRequest) throws BusinessException;

}
