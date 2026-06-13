package com.drstrong.health.third.party.esign.asign.service;

import com.drstrong.health.third.party.model.esign.asign.request.AddSignerRequest;
import com.drstrong.health.third.party.model.esign.asign.request.AsignNotifyResultRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CeateEsignRequest;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/18
 */
public interface IAsignService {

    void createContract(CreateContractRequest createContractRequest);

    String addSigner(AddSignerRequest addSignerRequest);


    /**
     * 创建电子签章
     *
     * @param ceateEsignRequest 添加签名者请求
     */
    void createEsign(CeateEsignRequest ceateEsignRequest);

    String signResult(AsignNotifyResultRequest paramVO);

    String getContractPwdSignUrl(String contractNo);
}
