package com.drstrong.health.user.service.tax;

import com.drstrong.health.user.dto.request.contract.AccountReSignRequest;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/24
 */
public interface ITaxService {

    void reCertify(String operatorUserName, Long taxId);

    void reSign(AccountReSignRequest accountReSignRequest);
}
