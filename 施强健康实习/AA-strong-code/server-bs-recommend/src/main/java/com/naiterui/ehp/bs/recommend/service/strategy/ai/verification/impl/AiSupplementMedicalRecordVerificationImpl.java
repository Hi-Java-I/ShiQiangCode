package com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.impl;

import com.naiterui.ehp.bs.recommend.bo.ai.AiCheckPreVerificationBO;
import com.naiterui.ehp.bs.recommend.service.strategy.ai.verification.IAiPreVerificationStrategy;
import org.springframework.stereotype.Service;

@Service("supplementRecord_issuance_verification")
public class AiSupplementMedicalRecordVerificationImpl implements IAiPreVerificationStrategy {

    @Override
    public Boolean checkPreVerification(AiCheckPreVerificationBO bo) {
        return Boolean.TRUE;
    }
}
