package com.drstrong.health.user.service.contract.strategy;

import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.third.party.model.esign.asign.request.CreateContractRequest;
import com.drstrong.health.user.dto.response.DoctorSimpleUserInfoResponse;
import com.drstrong.health.user.enums.SceneTypeEnum;

import java.util.LinkedHashMap;


/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/11/9
 */
public abstract class ContractStrategy {

    public abstract void agreeContract(Long ucUserId);

    public abstract SceneTypeEnum getSceneTypeEnum();

    public abstract Integer preCheck(Long ucUserId);

    public LinkedHashMap<String, String> buildParams(DoctorSimpleUserInfoResponse doctorEntity) {
        return CreateContractRequest.isEntrustToSignTheAgreement(doctorEntity.getName(), doctorEntity.getIdCard());
    }

    public Integer needCompanySign() {
        return YesNoEnum.YES.getValue();
    }
}
